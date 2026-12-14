import { HttpErrorResponse, HttpResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormBuilder, FormControl, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { User } from 'src/app/model/user';
import { UserLogin } from 'src/app/model/user-login';
import { AuthService } from 'src/app/service/auth.service';

@Component({
	selector: 'app-login',
	templateUrl: './login.component.html',
	styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit, OnDestroy {
	loginFormGroup: FormGroup;
	submittingForm = false;
	hidePassword = true;

	private subscriptions: Subscription[] = [];

	constructor(
		private authService: AuthService,
		private router: Router,
		private formBuilder: FormBuilder,
		private matSnackbar: MatSnackBar) { }

	get email() { return this.loginFormGroup.get('email'); }
	get password() { return this.loginFormGroup.get('password'); }

	ngOnInit(): void {
		if (this.authService.isUserLoggedIn()) {
			this.router.navigateByUrl('/');
			return;
		}

		this.loginFormGroup = this.formBuilder.group({
			email: new FormControl('', [Validators.required]),
			password: new FormControl('', [Validators.required])
		});
	}

	ngOnDestroy(): void {
		this.subscriptions.forEach(sub => sub.unsubscribe());
	}

	handleLogin(): void {
		if (this.loginFormGroup.invalid) {
			this.loginFormGroup.markAllAsTouched();
			return;
		}

		this.submittingForm = true;
		const userLogin = new UserLogin();
		userLogin.email = this.email?.value?.trim();
		userLogin.password = this.password?.value;

		this.subscriptions.push(
			this.authService.login(userLogin).subscribe({
				next: (response: HttpResponse<User>) => {
					const authToken = response.headers.get('Jwt-Token');
					this.authService.storeTokenInCache(authToken);
					this.authService.storeAuthUserInCache(response.body);
					this.submittingForm = false;
					this.router.navigateByUrl('/');
				},
				error: (_errorResponse: HttpErrorResponse) => {
					this.matSnackbar.open('Incorrect username or password.', 'Close', {
						duration: 4000,
						panelClass: ['food-snackbar-error']
					});
					this.submittingForm = false;
				}
			})
		);
	}
}
