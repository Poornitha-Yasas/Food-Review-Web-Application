import { Component, OnDestroy, OnInit } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Subject, Subscription } from 'rxjs';
import { debounceTime } from 'rxjs/operators';
import { CUISINE_OPTIONS, FoodReview, ReviewStats } from 'src/app/model/food-review';
import { FoodReviewService } from 'src/app/service/food-review.service';
import { ReviewDetailDialogComponent, ReviewDetailDialogResult } from '../review-detail-dialog/review-detail-dialog.component';
import { ReviewFormDialogComponent } from '../review-form-dialog/review-form-dialog.component';

@Component({
	selector: 'app-home',
	templateUrl: './home.component.html',
	styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit, OnDestroy {
	reviews: FoodReview[] = [];
	stats: ReviewStats | null = null;
	cuisines = ['All', ...CUISINE_OPTIONS];
	search = '';
	cuisine = 'All';
	minRating = 0;
	sort: 'newest' | 'highest' | 'likes' = 'newest';
	favoritesOnly = false;
	loading = false;

	private search$ = new Subject<void>();
	private subs: Subscription[] = [];

	constructor(
		private service: FoodReviewService,
		private dialog: MatDialog,
		private snackbar: MatSnackBar) { }

	ngOnInit(): void {
		this.subs.push(
			this.search$.pipe(debounceTime(300)).subscribe(() => this.load()),
			this.service.openCreateDialog$.subscribe(() => this.openCreate())
		);
		this.load();
	}

	ngOnDestroy(): void {
		this.subs.forEach(s => s.unsubscribe());
	}

	onSearchChange(): void {
		this.search$.next();
	}

	load(): void {
		this.loading = true;
		this.service.getReviews({
			search: this.search,
			cuisine: this.cuisine,
			minRating: this.minRating,
			favoritesOnly: this.favoritesOnly,
			sort: this.sort
		}).subscribe({
			next: list => { this.reviews = list; this.loading = false; },
			error: () => { this.loading = false; }
		});
		this.service.getStats().subscribe(s => this.stats = s);
	}

	openCreate(review: FoodReview | null = null): void {
		this.dialog.open(ReviewFormDialogComponent, {
			data: review,
			width: '720px',
			maxWidth: '95vw',
			panelClass: 'food-dialog-panel',
			autoFocus: false
		}).afterClosed().subscribe(saved => {
			if (saved) { this.load(); }
		});
	}

	openDetail(review: FoodReview): void {
		this.dialog.open(ReviewDetailDialogComponent, {
			data: review,
			width: '680px',
			maxWidth: '95vw',
			panelClass: 'food-dialog-panel',
			autoFocus: false
		}).afterClosed().subscribe((result: ReviewDetailDialogResult | null) => {
			if (!result) { return; }
			if (result.action === 'edit') {
				this.openCreate(result.review);
			} else if (result.action === 'delete') {
				this.delete(result.review);
			} else {
				this.load();
			}
		});
	}

	delete(review: FoodReview): void {
		if (!confirm(`Delete review for "${review.dishName}"?`)) { return; }
		this.service.deleteReview(review.id).subscribe(() => {
			this.snackbar.open('Review deleted', 'OK', { duration: 2500, panelClass: ['food-snackbar-success'] });
			this.load();
		});
	}

	like(review: FoodReview, e: Event): void {
		e.stopPropagation();
		this.service.likeReview(review.id).subscribe(u => {
			review.likeCount = u.likeCount;
			if (this.stats) { this.stats.totalLikes++; }
		});
	}

	toggleFavorite(review: FoodReview, e: Event): void {
		e.stopPropagation();
		this.service.toggleFavorite(review.id).subscribe(u => {
			review.isFavorite = u.isFavorite;
			if (this.favoritesOnly) { this.load(); } else { this.service.getStats().subscribe(s => this.stats = s); }
		});
	}
}
