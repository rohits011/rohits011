import { bootstrapApplication } from '@angular/platform-browser';
import { App } from './app/app';
import { appConfig } from './app/app.config';
import { loadConfig } from './app/core/config';

loadConfig()
  .then(cfg => bootstrapApplication(App, appConfig(cfg)))
  .catch(err => {
    console.error(err);
    const p = document.createElement('p');
    p.style.cssText = 'font-family:sans-serif;padding:24px';
    p.textContent = 'CareerForge could not start: the configuration could not be loaded. Please try again later.';
    document.body.replaceChildren(p);
  });
