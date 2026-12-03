const fs=require('node:fs');
const vm=require('node:vm');
const assert=require('node:assert/strict');

const folders={
  buffet:["11BQMxxlhqx3G2DtQgagIXwKfVp-Hph4I","1cx3c2EE11XSCjA5immb1HyR9vMI0JUOC","188R17oFa257-nJEdJbeARROk4EaiP-xO"],
  monteiro:["1s6etIzTbH9ouYCMak0Kzji1wmhlCd-Ho","1gmtcUezsO9GHV6b7j21YjhsYyPfPs8Np","1ip_b8hEQkWxZpIqGGuM3rhMUsW7Wrc2Z"]
};
for(const brand of ['buffet','monteiro']){
  const html=fs.readFileSync(brand+'/index.html','utf8');
  const scripts=[...html.matchAll(/<script(?:\s[^>]*)?>([\s\S]*?)<\/script>/g)];
  assert.equal(scripts.length,1,brand+': expected one inline script');
  const code=scripts[0][1];
  new vm.Script(code,{filename:brand+'/index.html'});
  for(const id of folders[brand])assert.ok(code.includes(id),brand+': missing Drive folder '+id);
  assert.ok(code.includes('data-mask="cnpj"'),brand+': missing CNPJ input mask');
  assert.ok(code.includes('data-mask="money"'),brand+': missing currency input masks');
  assert.ok(code.includes('suite-brand-backup'),brand+': missing company backup');
  const from=code.indexOf('function parseMoney(');
  const to=code.indexOf('const esc',from);
  assert.ok(from>=0 && to>from);
  const ctx=vm.createContext({});
  vm.runInContext(code.slice(from,to),ctx);
  assert.equal(vm.runInContext("parseMoney('R$ 1.234,56')",ctx),1234.56);
  assert.equal(vm.runInContext("parseMoney('9.999,99')",ctx),9999.99);
  assert.equal(vm.runInContext("parseMoney(1053.5)",ctx),1053.5);
  assert.equal(vm.runInContext("moneyDraft('1234,5')",ctx),'1.234,5');
  assert.equal(vm.runInContext("maskDoc('12345678901')",ctx),'123.456.789-01');
  assert.equal(vm.runInContext("maskCnpj('12345678000195')",ctx),'12.345.678/0001-95');
  assert.equal(vm.runInContext("maskCnpj('12AB5678000195')",ctx),'12.AB5.678/0001-95');
  assert.equal(vm.runInContext("validDocument('12345678901')",ctx),true);
  assert.equal(vm.runInContext("validDocument('1234')",ctx),false);
  const startBackup=code.indexOf('function brandBackup(){');
  const endBackup=code.indexOf('function restoreBrandBackup',startBackup);
  assert.ok(startBackup>=0&&endBackup>startBackup,'backup functions missing');
  const state={
    initial:{'buffet:2026':1200,'monteiro:2026':2500},
    profiles:{buffet:{cnpj:'12345678000195',opening:'2026-01-01'},monteiro:{cnpj:'12345678000195',opening:'2026-01-01'}},
    notes:[{id:'b',brand:'buffet'},{id:'m',brand:'monteiro'}],
    transactions:[{brand:'buffet'},{brand:'monteiro'}],
    admin:{eventos:[{brand:'buffet'},{brand:'monteiro'}],contratos:[],contatos:[],equipe:[],estoque:[],tarefas:[]}
  };
  const backup=vm.runInNewContext(code.slice(startBackup,endBackup)+';brandBackup()', {state,BRAND:brand});
  assert.equal(backup.notes.length,1);
  assert.equal(backup.notes[0].brand,brand);
  assert.equal(backup.transactions.length,1);
  assert.equal(Object.keys(backup.initial).length,1);
  assert.ok(Object.keys(backup.initial)[0].startsWith(brand+':'));
  console.log('PASSOU: '+brand+' — sintaxe, máscara BRL, CPF/CNPJ, backup e pastas Drive');
}
