export interface ReviewComment {
	id: number;
	authorName: string;
	content: string;
	createdAt: string;
}

export interface FoodReview {
	id: number;
	dishName: string;
	restaurantName: string;
	location: string;
	cuisine: string;
	priceRange: string;
	rating: number;
	reviewText: string;
	imageUrl: string;
	likeCount: number;
	isFavorite: boolean;
	visitedDate: string;
	createdAt: string;
	updatedAt: string;
	comments: ReviewComment[];
}

export interface ReviewStats {
	totalReviews: number;
	averageRating: number;
	totalLikes: number;
	favoriteCount: number;
	topCuisine: string;
}

export const CUISINE_OPTIONS: string[] = [
	'Burgers',
	'Pizza',
	'Sri Lankan',
	'Japanese',
	'Italian',
	'Street Food',
	'Desserts',
	'Cafe & Drinks',
	'Seafood',
	'Other'
];

export const PRICE_OPTIONS: { value: string; label: string }[] = [
	{ value: '$', label: '$ Budget' },
	{ value: '$$', label: '$$ Moderate' },
	{ value: '$$$', label: '$$$ Fine Dining' }
];
