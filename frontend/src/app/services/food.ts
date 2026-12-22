
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class FoodService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/menu';

  getAllFoodItems(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl + '/database');
  }

  addFoodItem(foodItem: any): Observable<any> {
    return this.http.post<any>(this.apiUrl, foodItem);
  }

  updateFoodItem(id: number, foodItem: any): Observable<any> {
    return this.http.put<any>(
      `${this.apiUrl}/${id}`,
      foodItem
    );
  }

  deleteFoodItem(id: number): Observable<any> {
    return this.http.delete(
      `${this.apiUrl}/${id}`,
      { responseType: 'text' }
    );
  }

}
