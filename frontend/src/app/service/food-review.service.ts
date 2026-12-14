import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, Subject } from 'rxjs';
import { environment } from 'src/environments/environment';
import { FoodReview, ReviewComment, ReviewStats } from '../model/food-review';

export interface ReviewFilterParams {
	search?: string;
	cuisine?: string;
	minRating?: number;
	favoritesOnly?: boolean;
	sort?: 'newest' | 'highest' | 'likes';
}

@Injectable({
	providedIn: 'root'
})
export class FoodReviewService {
	private apiUrl = `${environment.apiUrl}/reviews`;
	openCreateDialog$ = new Subject<void>();

	constructor(private http: HttpClient) { }

	triggerCreateReviewDialog(): void {
		this.openCreateDialog$.next();
	}

	getReviews(filters: ReviewFilterParams = {}): Observable<FoodReview[]> {
		let params = new HttpParams();
		if (filters.search && filters.search.trim()) {
			params = params.set('search', filters.search.trim());
		}
		if (filters.cuisine && filters.cuisine !== 'All') {
			params = params.set('cuisine', filters.cuisine);
		}
		if (filters.minRating && filters.minRating > 0) {
			params = params.set('minRating', filters.minRating.toString());
		}
		if (filters.favoritesOnly) {
			params = params.set('favoritesOnly', 'true');
		}
		if (filters.sort) {
			params = params.set('sort', filters.sort);
		}
		return this.http.get<FoodReview[]>(this.apiUrl, { params });
	}

	getStats(): Observable<ReviewStats> {
		return this.http.get<ReviewStats>(`${this.apiUrl}/stats`);
	}

	getReviewById(id: number): Observable<FoodReview> {
		return this.http.get<FoodReview>(`${this.apiUrl}/${id}`);
	}

	createReview(formData: FormData): Observable<FoodReview> {
		return this.http.post<FoodReview>(this.apiUrl, formData);
	}

	updateReview(id: number, formData: FormData): Observable<FoodReview> {
		return this.http.put<FoodReview>(`${this.apiUrl}/${id}`, formData);
	}

	deleteReview(id: number): Observable<void> {
		return this.http.delete<void>(`${this.apiUrl}/${id}`);
	}

	likeReview(id: number): Observable<FoodReview> {
		return this.http.post<FoodReview>(`${this.apiUrl}/${id}/like`, {});
	}

	toggleFavorite(id: number): Observable<FoodReview> {
		return this.http.post<FoodReview>(`${this.apiUrl}/${id}/favorite`, {});
	}

	addComment(reviewId: number, content: string, authorName = 'Admin'): Observable<ReviewComment> {
		return this.http.post<ReviewComment>(`${this.apiUrl}/${reviewId}/comments`, {
			content,
			authorName
		});
	}

	deleteComment(reviewId: number, commentId: number): Observable<void> {
		return this.http.delete<void>(`${this.apiUrl}/${reviewId}/comments/${commentId}`);
	}
}
