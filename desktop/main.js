'use strict';
const {app, BrowserWindow, shell, session} = require('electron');
const path = require('node:path');
const fs = require('node:fs');

const cfg = JSON.parse(fs.readFileSync(path.join(__dirname,'app','brand.json'),'utf8'));
const userDir = path.join(app.getPath('appData'), 'ERP-' + cfg.code);
app.setName(cfg.title);
app.setPath('userData',userDir);
app.setAppUserModelId('br.com.monteiro.erp.' + cfg.code);

function launch() {
  const window = new BrowserWindow({
    title: cfg.title + ' — Gestão Empresarial',
    width: 1250,
    height: 850,
    minWidth: 780,
    minHeight: 580,
    backgroundColor: cfg.background,
    autoHideMenuBar: true,
    webPreferences: {
      nodeIntegration: false,
      contextIsolation: true,
      sandbox: true,
      webSecurity: true
    }
  });
  window.loadFile(path.join(__dirname,'app','index.html'));
  window.webContents.setWindowOpenHandler(({url})=>{
    if (url.startsWith('https://')) shell.openExternal(url);
    return {action:'deny'};
  });
  window.webContents.on('will-navigate',(event,url)=>{
    const expected = 'file://' + path.join(__dirname,'app','index.html').replace(/\\/g,'/');
    if (url.startsWith(expected)) return;
    event.preventDefault();
    if (url.startsWith('https://')) shell.openExternal(url);
  });
}

app.whenReady().then(()=>{
  session.defaultSession.on('will-download',(_event,item)=>{
    item.setSaveDialogOptions({
      title:'Salvar documento',
      defaultPath: path.join(app.getPath('downloads'),item.getFilename())
    });
  });
  launch();
  app.on('activate',()=>{if(BrowserWindow.getAllWindows().length===0)launch()});
});
app.on('window-all-closed',()=>{if(process.platform!=='darwin')app.quit()});
