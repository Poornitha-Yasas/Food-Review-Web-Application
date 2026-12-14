import { Component, OnDestroy, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { AuthService } from 'src/app/service/auth.service';
import { FoodReviewService } from 'src/app/service/food-review.service';

@Component({
	selector: 'app-header',
	templateUrl: './header.component.html',
	styleUrls: ['./header.component.css']
})
export class HeaderComponent implements OnInit, OnDestroy {
	isUserLoggedIn = false;
	private subscriptions: Subscription[] = [];

	constructor(
		private authService: AuthService,
		private foodReviewService: FoodReviewService,
		private router: Router) { }

	ngOnInit(): void {
		this.isUserLoggedIn = this.authService.isUserLoggedIn();

		this.subscriptions.push(
			this.authService.loginSubject.subscribe(() => {
				this.isUserLoggedIn = true;
			}),
			this.authService.logoutSubject.subscribe(() => {
				this.isUserLoggedIn = false;
			})
		);
	}

	ngOnDestroy(): void {
		this.subscriptions.forEach(sub => sub.unsubscribe());
	}

	onAddReview(): void {
		if (this.router.url !== '/') {
			this.router.navigateByUrl('/').then(() => {
				setTimeout(() => this.foodReviewService.triggerCreateReviewDialog(), 80);
			});
		} else {
			this.foodReviewService.triggerCreateReviewDialog();
		}
	}

	onLogout(): void {
		this.authService.logout();
		this.router.navigateByUrl('/login');
	}
}
