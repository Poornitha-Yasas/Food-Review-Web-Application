import { Component, Inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { CUISINE_OPTIONS, FoodReview, PRICE_OPTIONS } from 'src/app/model/food-review';
import { FoodReviewService } from 'src/app/service/food-review.service';

@Component({
	selector: 'app-review-form-dialog',
	templateUrl: './review-form-dialog.component.html',
	styleUrls: ['./review-form-dialog.component.css']
})
export class ReviewFormDialogComponent implements OnInit {
	reviewForm: FormGroup;
	cuisineOptions = CUISINE_OPTIONS;
	priceOptions = PRICE_OPTIONS;
	stars = [1, 2, 3, 4, 5];
	hoveredStar = 0;
	selectedFile: File | null = null;
	previewUrl = '';
	submitting = false;
	isEditMode = false;

	constructor(
		private fb: FormBuilder,
		private foodReviewService: FoodReviewService,
		private snackbar: MatSnackBar,
		private dialogRef: MatDialogRef<ReviewFormDialogComponent>,
		@Inject(MAT_DIALOG_DATA) public existingReview: FoodReview | null
	) { }

	get selectedRating(): number {
		return this.reviewForm?.get('rating')?.value || 5;
	}

	ngOnInit(): void {
		this.isEditMode = !!this.existingReview;
		const today = new Date().toISOString().split('T')[0];

		this.reviewForm = this.fb.group({
			dishName: [this.existingReview?.dishName || '', [Validators.required]],
			restaurantName: [this.existingReview?.restaurantName || '', [Validators.required]],
			location: [this.existingReview?.location || ''],
			cuisine: [this.existingReview?.cuisine || 'Burgers', [Validators.required]],
			priceRange: [this.existingReview?.priceRange || '$$', [Validators.required]],
			rating: [this.existingReview?.rating || 5, [Validators.required]],
			visitedDate: [this.existingReview?.visitedDate || today],
			imageUrl: [this.existingReview?.imageUrl || ''],
			reviewText: [this.existingReview?.reviewText || '']
		});

		this.previewUrl = this.existingReview?.imageUrl || '';
	}

	setRating(star: number): void {
		this.reviewForm.patchValue({ rating: star });
	}

	setPriceRange(price: string): void {
		this.reviewForm.patchValue({ priceRange: price });
	}

	getRatingLabel(rating: number): string {
		const labels: Record<number, string> = {
			1: 'Skip It',
			2: 'Below Average',
			3: 'Good',
			4: 'Really Great',
			5: 'Must Try!'
		};
		return labels[rating] || 'Must Try!';
	}

	onFileSelected(event: Event): void {
		const input = event.target as HTMLInputElement;
		if (input.files && input.files.length > 0) {
			const file = input.files[0];
			this.selectedFile = file;
			const reader = new FileReader();
			reader.onload = () => {
				this.previewUrl = reader.result as string;
			};
			reader.readAsDataURL(file);
		}
	}

	onImageUrlInput(): void {
		if (!this.selectedFile) {
			this.previewUrl = (this.reviewForm.get('imageUrl')?.value || '').trim();
		}
	}

	clearPhoto(): void {
		this.selectedFile = null;
		this.previewUrl = '';
		this.reviewForm.patchValue({ imageUrl: '' });
	}

	onSubmit(): void {
		if (this.reviewForm.invalid) {
			this.reviewForm.markAllAsTouched();
			return;
		}

		this.submitting = true;
		const val = this.reviewForm.value;
		const formData = new FormData();
		formData.append('dishName', val.dishName);
		formData.append('restaurantName', val.restaurantName);
		formData.append('location', val.location || '');
		formData.append('cuisine', val.cuisine || 'Other');
		formData.append('priceRange', val.priceRange || '$$');
		formData.append('rating', String(val.rating || 5));
		formData.append('visitedDate', val.visitedDate || '');
		formData.append('reviewText', val.reviewText || '');
		formData.append('imageUrl', val.imageUrl || '');

		if (this.selectedFile) {
			formData.append('image', this.selectedFile);
		}

		const request$ = this.isEditMode && this.existingReview
			? this.foodReviewService.updateReview(this.existingReview.id, formData)
			: this.foodReviewService.createReview(formData);

		request$.subscribe({
			next: (savedReview: FoodReview) => {
				this.submitting = false;
				this.snackbar.open(
					this.isEditMode ? 'Review updated!' : 'Food review published!',
					'OK',
					{ duration: 3000, panelClass: ['food-snackbar-success'] }
				);
				this.dialogRef.close(savedReview);
			},
			error: () => {
				this.submitting = false;
				this.snackbar.open('Could not save review. Please try again.', 'Close', {
					duration: 4000,
					panelClass: ['food-snackbar-error']
				});
			}
		});
	}

	close(): void {
		this.dialogRef.close(null);
	}
}
