import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { PaginationComponent } from '../pagination/pagination.component';
import { ApiService } from '../service/api.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-product',
  imports: [CommonModule, PaginationComponent],
  templateUrl: './product.component.html',
  styleUrl: './product.component.css'
})
export class ProductComponent implements OnInit {
  constructor(private apiService: ApiService, private router: Router) {}

  allProducts: any[] = [];
  filteredProducts: any[] = []; 
  products: any[] = []; 
  
  message: string = '';
  currentPage: number = 1;
  totalPages: number = 0;
  itemsPerPage: number = 10;
  isLoading: boolean = true;
  
  // State variables for filtering
  isLowStockActive: boolean = false;
  currentSearchTerm: string = ''; 

  ngOnInit(): void {
    this.fetchProducts();
  }

  // FETCH PRODUCTS
  fetchProducts(): void {
    this.isLoading = true; 
    this.apiService.getAllProducts().subscribe({
      next: (res: any) => {
        this.allProducts = res.products || [];  
        
        // Reset filtering state upon fresh fetch to show all products initially
        this.isLowStockActive = false;
        this.currentSearchTerm = '';
        this.filteredProducts = this.allProducts;
        
        this.applyPagination(this.filteredProducts); 
        this.isLoading = false; 
      },
      error: (error) => {
        this.showMessage(
          error?.error?.message ||
          error?.message ||
          'Unable to fetch products' + error
        );
        this.isLoading = false; 
      },
    });
  }

  // 1. Handler for the Low Stock button click (Toggles the filter state)
  filterByLowStock(): void {
    // Toggle the filter state
    this.isLowStockActive = !this.isLowStockActive;
    
    // Apply all filters based on the new state
    this.applyAllFilters();
  }

  // 2. Handler for the Name Search input
  filterByName(searchTerm: string): void {
    // Update the search term state
    this.currentSearchTerm = searchTerm;
    
    // Apply all filters based on the new term
    this.applyAllFilters();
  }

  // 3. Centralized function to apply BOTH filters and update pagination
  applyAllFilters(): void {
    let tempProducts = this.allProducts;
    const nameTerm = this.currentSearchTerm ? this.currentSearchTerm.toLowerCase().trim() : '';

    // Step 1: Apply Name Filter to the full list
    if (nameTerm) {
      tempProducts = tempProducts.filter(product =>
        product.name.toLowerCase().includes(nameTerm)
      );
    }
    
    // Step 2: Apply Low Stock Filter to the current (potentially name-filtered) list
    if (this.isLowStockActive) {
      tempProducts = tempProducts.filter(product => 
        product.stockQuantity <= 20
      );
    }
    
    // Final result is the new list for pagination
    this.filteredProducts = tempProducts;
    
    // Reset to page 1 and apply pagination
    this.currentPage = 1;
    this.applyPagination(this.filteredProducts);
  }

  // EXTRACTED PAGINATION LOGIC
  applyPagination(sourceArray: any[]): void {
    this.totalPages = Math.ceil(sourceArray.length / this.itemsPerPage);
    
    // Ensure currentPage is valid for the new array size
    if (this.currentPage > this.totalPages && this.totalPages > 0) {
        this.currentPage = this.totalPages;
    } else if (this.totalPages === 0) {
        this.currentPage = 1;
    }
    
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    const endIndex = this.currentPage * this.itemsPerPage;
    
    // products is the array bound to the HTML (the current page slice)
    this.products = sourceArray.slice(startIndex, endIndex);
  }

  // CRITICAL FIX: onPageChange must only slice the existing filtered list
  onPageChange(page: number): void {
    this.currentPage = page;
    this.applyPagination(this.filteredProducts);
  }

  // DELETE A PRODUCT
  handleProductDelete(productId: string): void {
    if (window.confirm('Are you sure you want to delete this product?')) {
      this.apiService.deleteProduct(productId).subscribe({
        next: (res: any) => {
          if (res.status === 200) {
            this.showMessage('Product deleted successfully');
            // Re-fetch all products and re-apply current filters
            this.fetchProducts(); 
          }
        },
        error: (error) => {
          this.showMessage(
            error?.error?.message ||
            error?.message ||
            'Unable to Delete product' + error
          );
        },
      });
    }
  }

  // NAVIGATE TO ADD PRODUCT PAGE
  navigateToAddProductPage(): void {
    this.router.navigate(['/add-product']);
  }

  // NAVIGATE TO EDIT PRODUCT PAGE
  navigateToEditProductPage(productId: string): void {
    this.router.navigate([`/edit-product/${productId}`]);
  }

  // SHOW ERROR
  showMessage(message: string) {
    this.message = message;
    setTimeout(() => {
      this.message = '';
    }, 4000);
  }
}