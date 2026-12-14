import { Injectable } from '@angular/core';
import { HttpRequest, HttpHandler, HttpEvent, HttpInterceptor } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { AuthService } from '../service/auth.service';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
	constructor(private authService: AuthService) { }

	intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
		const token = this.authService.getAuthTokenFromCache();
		if (!token || !request.url.startsWith(environment.apiUrl) || request.url.endsWith('/login')) {
			return next.handle(request);
		}
		return next.handle(request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
	}
}
