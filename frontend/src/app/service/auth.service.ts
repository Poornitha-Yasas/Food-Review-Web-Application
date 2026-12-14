import { HttpClient, HttpResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { JwtHelperService } from '@auth0/angular-jwt';
import { Observable, Subject } from 'rxjs';
import { environment } from 'src/environments/environment';
import { User } from '../model/user';
import { UserLogin } from '../model/user-login';

@Injectable({
	providedIn: 'root'
})
export class AuthService {
	logoutSubject = new Subject<boolean>();
	loginSubject = new Subject<User>();
	private host = environment.apiUrl;
	private jwtService = new JwtHelperService();

	constructor(private httpClient: HttpClient) { }

	login(userLogin: UserLogin): Observable<HttpResponse<User>> {
		return this.httpClient.post<User>(`${this.host}/login`, userLogin, { observe: 'response' });
	}

	logout(): void {
		localStorage.removeItem('authUser');
		localStorage.removeItem('authToken');
		this.logoutSubject.next(true);
	}

	storeTokenInCache(authToken: string | null): void {
		if (authToken) {
			localStorage.setItem('authToken', authToken);
		}
	}

	getAuthTokenFromCache(): string | null {
		return localStorage.getItem('authToken');
	}

	storeAuthUserInCache(authUser: User | null): void {
		if (authUser) {
			localStorage.setItem('authUser', JSON.stringify(authUser));
			this.loginSubject.next(authUser);
		}
	}

	isUserLoggedIn(): boolean {
		const token = this.getAuthTokenFromCache();
		if (token) {
			try {
				if (this.jwtService.decodeToken(token)?.sub && !this.jwtService.isTokenExpired(token)) {
					return true;
				}
			} catch {
				// invalid token, fall through to logout
			}
		}
		this.logout();
		return false;
	}
}
