import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { tokenInterceptor } from './app/login/auth-services/token.interceptor';
import {routes} from './app/app.routes';
import {provideRouter} from '@angular/router';
import {AppComponent} from './app/app.component';
import {bootstrapApplication} from '@angular/platform-browser';


bootstrapApplication(AppComponent, {
  providers: [
    provideRouter(routes),
    provideHttpClient(withInterceptors([tokenInterceptor])),
    provideHttpClient(),
  ]
});
