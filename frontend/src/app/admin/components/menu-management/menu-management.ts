
import { Component, computed, inject, OnInit, OnDestroy, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { FoodService } from '../../../services/food';
// import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-menu-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './menu-management.html',
  styleUrl: './menu-management.css'
})
export class MenuManagement implements OnInit, OnDestroy {

  private foodService = inject(FoodService);
  private messageTimer: ReturnType<typeof setTimeout> | null = null;

foodItems = signal<any[]>([]);

loading = signal(false);
saving = signal(false);
  deletingId: number | null = null;
  editingId: number | null = null;

successMessage = signal('');
errorMessage = signal('');
searchQuery = signal('');
selectedCategory = signal('All');
selectedType = signal('All');

readonly filteredFoodItems = computed(() => {
  const query = this.searchQuery().trim().toLowerCase();

  return this.foodItems().filter(item => {
    const matchesSearch = !query ||
      item.name?.toLowerCase().includes(query);
    const matchesCategory = this.selectedCategory() === 'All' ||
      item.category === this.selectedCategory();
    const matchesType = this.selectedType() === 'All' ||
      item.type === this.selectedType();

    return matchesSearch && matchesCategory && matchesType;
  });
});

  showAddForm = false;
  showEditForm = false;

  newFood = {
    name: '',
    price: 0,
    category: 'Breakfast',
    type: 'Veg',
    description: '',
    image: '',
    healthy: false,
    available: true
  };

  editFood = {
    id: 0,
    name: '',
    price: 0,
    category: 'Breakfast',
    type: 'Veg',
    description: '',
    image: '',
    healthy: false,
    available: true
  };

  ngOnInit(): void {
    this.loadFoodItems();
  }

  ngOnDestroy(): void {
    this.clearMessageTimer();
  }

  clearMessageTimer(): void {
    if (this.messageTimer) {
      clearTimeout(this.messageTimer);
      this.messageTimer = null;
    }
  }

  clearMessages(): void {
    this.clearMessageTimer();
    this.successMessage.set('');
    this.errorMessage.set('');
  }

  showSuccess(message: string): void {
    this.clearMessageTimer();

    this.errorMessage.set('');
    this.successMessage.set(message);

    this.messageTimer = setTimeout(() => {
      this.successMessage.set('');
      this.messageTimer = null;
    }, 3000);
  }

  showError(message: string): void {
    this.clearMessageTimer();
    this.successMessage.set('');
    this.errorMessage.set(message);
  }

  loadFoodItems(): void {
    this.loading.set(true);

    this.foodService.getAllFoodItems()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: response => {
          this.foodItems.set(response);
        },
        error: error => {
          console.error('Loading error:', error);
          this.showError('Unable to load food items.');
        }
      });
  }

  openAddForm(): void {
    console.log('Opening add form');
    this.clearMessages();
    this.showEditForm = false;
    this.showAddForm = true;
    this.resetForm();
  }

  closeAddForm(): void {
    this.showAddForm = false;
    this.resetForm();
  }

  resetForm(): void {
    this.newFood = {
      name: '',
      price: 0,
      category: 'Breakfast',
      type: 'Veg',
      description: '',
      image: '',
      healthy: false,
      available: true
    };
  }

  addFoodItem(): void {
    if (this.saving()) return;

    this.clearMessages();

    if (!this.newFood.name.trim() || this.newFood.price <= 0) {
      this.showError('Enter a valid food name and price.');
      return;
    }

    this.saving.set(true);

    this.foodService.addFoodItem(this.newFood)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: response => {
          this.foodItems.update(items => [...items, response]);
          
          this.showAddForm = false;
          this.resetForm();
          this.showSuccess('Food item added successfully!');
        },
        error: error => {
          console.error('Add error:', error);
          this.showError('Unable to add food item.');
        }
      });
  }

  openEditForm(item: any): void {
    this.clearMessages();

    this.showAddForm = false;
    this.showEditForm = true;

    this.editFood = {
      id: item.id,
      name: item.name,
      price: item.price,
      category: item.category,
      type: item.type,
      description: item.description || '',
      image: item.image || '',
      healthy: item.healthy ?? false,
      available: item.available ?? true
    };
  }

  closeEditForm(): void {
    this.showEditForm = false;
    this.editingId = null;
  }

  updateFoodItem(): void {
    if (this.saving()) return;
    console.log('Updating food item:', this.editFood);
    this.clearMessages();

    if (!this.editFood.name.trim() || this.editFood.price <= 0) {
      this.showError('Enter a valid food name and price.');
      return;
    }

    const id = this.editFood.id;
    this.saving.set(true);
    this.editingId = id;

    const updatedFood = {
      name: this.editFood.name,
      price: this.editFood.price,
      category: this.editFood.category,
      type: this.editFood.type,
      description: this.editFood.description,
      image: this.editFood.image,
      healthy: this.editFood.healthy,
      available: this.editFood.available
    };

    this.foodService.updateFoodItem(id, updatedFood)
      .pipe(finalize(() => {
        this.saving.set(false);
        this.editingId = null;
      }))
      .subscribe({
        next: response => {
          this.foodItems.update(items =>
            items.map(item =>
              item.id === id
                ? { ...item, ...updatedFood, ...response }
                : item
            )
          );

          this.showEditForm = false;
          this.showSuccess('Food item updated successfully!');
        },
        error: error => {
          console.error('Update error:', error);
          this.showError('Unable to update food item.');
        }
      });
  }

  deleteFoodItem(id: number): void {
    if (this.deletingId !== null) return;

    const confirmed = window.confirm(
      'Are you sure you want to delete this food item?'
    );

    if (!confirmed) return;

    this.clearMessages();
    this.deletingId = id;

    this.foodService.deleteFoodItem(id)
      .pipe(finalize(() => this.deletingId = null))
      .subscribe({
        next: () => {
          this.foodItems.update(items =>
            items.filter(item => item.id !== id)
          );

          this.showSuccess('Food item deleted successfully!');
        },
        error: error => {
          console.error('Delete error:', error);
          this.showError('Unable to delete food item.');
        }
      });
  }
}