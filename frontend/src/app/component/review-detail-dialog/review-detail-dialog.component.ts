import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { FoodReview, ReviewComment } from 'src/app/model/food-review';
import { FoodReviewService } from 'src/app/service/food-review.service';

export interface ReviewDetailDialogResult {
	action: 'edit' | 'delete' | 'updated';
	review: FoodReview;
}

@Component({
	selector: 'app-review-detail-dialog',
	templateUrl: './review-detail-dialog.component.html',
	styleUrls: ['./review-detail-dialog.component.css']
})
export class ReviewDetailDialogComponent {
	review: FoodReview;
	stars = [1, 2, 3, 4, 5];
	newComment = '';
	addingComment = false;
	hasChanges = false;

	constructor(
		@Inject(MAT_DIALOG_DATA) data: FoodReview,
		private dialogRef: MatDialogRef<ReviewDetailDialogComponent>,
		private foodReviewService: FoodReviewService,
		private snackbar: MatSnackBar
	) {
		this.review = { ...data, comments: [...(data.comments || [])] };
	}

	onLike(): void {
		this.foodReviewService.likeReview(this.review.id).subscribe({
			next: (updated) => {
				this.review = updated;
				this.hasChanges = true;
			}
		});
	}

	onToggleFavorite(): void {
		this.foodReviewService.toggleFavorite(this.review.id).subscribe({
			next: (updated) => {
				this.review = updated;
				this.hasChanges = true;
			}
		});
	}

	onAddComment(): void {
		const trimmed = this.newComment.trim();
		if (!trimmed) {
			return;
		}
		this.addingComment = true;
		this.foodReviewService.addComment(this.review.id, trimmed).subscribe({
			next: (created: ReviewComment) => {
				this.review.comments = [created, ...(this.review.comments || [])];
				this.newComment = '';
				this.addingComment = false;
				this.hasChanges = true;
			},
			error: () => {
				this.addingComment = false;
				this.snackbar.open('Failed to add tasting note.', 'Close', {
					duration: 3000,
					panelClass: ['food-snackbar-error']
				});
			}
		});
	}

	onDeleteComment(commentId: number): void {
		this.foodReviewService.deleteComment(this.review.id, commentId).subscribe({
			next: () => {
				this.review.comments = (this.review.comments || []).filter(c => c.id !== commentId);
				this.hasChanges = true;
			}
		});
	}

	onEdit(): void {
		this.dialogRef.close({ action: 'edit', review: this.review } as ReviewDetailDialogResult);
	}

	onDelete(): void {
		this.dialogRef.close({ action: 'delete', review: this.review } as ReviewDetailDialogResult);
	}

	close(): void {
		if (this.hasChanges) {
			this.dialogRef.close({ action: 'updated', review: this.review } as ReviewDetailDialogResult);
		} else {
			this.dialogRef.close(null);
		}
	}
}
