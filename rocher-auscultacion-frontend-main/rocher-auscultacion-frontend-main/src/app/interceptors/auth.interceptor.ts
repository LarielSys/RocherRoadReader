
import { HttpHandlerFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { environment } from '../../environments/environment.dev';


export function authInterceptor(
  req: HttpRequest<unknown>,
  next: HttpHandlerFn
) {
  const token = inject(AuthService).token();
  const excludedUrls = [environment.endpoints.authLogin];
  
  if (excludedUrls.some(url => req.url.includes(url))) {
    return next(req);
  }

  if (!token) return next(req);

  const newReq = req.clone({
    headers: req.headers.set('Authorization', `Bearer ${token}`),
  });
  console.log('Request URL:', req.urlWithParams);


  return next(newReq);
}
