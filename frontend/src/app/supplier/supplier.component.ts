import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ApiService } from '../service/api.service';
import { Router } from '@angular/router';

@Component({
    selector: 'app-supplier',
    imports: [CommonModule],
    templateUrl: './supplier.component.html',
    styleUrl: './supplier.component.css'
})
export class SupplierComponent implements OnInit {
  constructor(private apiService: ApiService, private router: Router) {}
  
  // 🆕 NEW: Stores all suppliers retrieved from the API
  allSuppliers: any[] = []; 
  // Existing: Stores the currently displayed (and filtered) suppliers
  suppliers: any[] = []; 
  message: string = '';

  ngOnInit(): void {
    this.getSuppliers();
  }

  getSuppliers(): void {
    this.apiService.getAllSuppliers().subscribe({
      next: (res: any) => {
        if (res.status === 200) {
          // 🆕 NEW: Store the full list and set the displayed list
          this.allSuppliers = res.suppliers;
          this.suppliers = res.suppliers; 
        } else {
          this.showMessage(res.message);
        }
      },
      error: (error) => {
        this.showMessage(
          error?.error?.message ||
            error?.message ||
            'Unable to get suppliers' + error
        );
      },
    });
  }

  // 🆕 NEW: Filtering logic based on search query
  filterSuppliers(query: string): void {
    const trimmedQuery = query.toLowerCase().trim();

    if (!trimmedQuery) {
      // If the query is empty, reset the displayed list to all suppliers
      this.suppliers = this.allSuppliers;
      return;
    }

    // Filter suppliers based on name, mobile number, or email
    this.suppliers = this.allSuppliers.filter(supplier => {
      // Check if any of the fields contain the search query
      return (
        supplier.name.toLowerCase().includes(trimmedQuery) ||
        supplier.mobileNumber.toLowerCase().includes(trimmedQuery) ||
        supplier.email.toLowerCase().includes(trimmedQuery)
      );
    });
  }


  //Navigate to ass supplier Page
  navigateToAddSupplierPage(): void {
    this.router.navigate([`/add-supplier`]);
  }

  //Navigate to edit supplier Page
  navigateToEditSupplierPage(supplierId: string): void {
    this.router.navigate([`/edit-supplier/${supplierId}`]);
  }

  //Delete a caetgory
  handleDeleteSupplier(supplierId: string):void{
    if (window.confirm("Are you sure you want to delete this supplier?")) {
      this.apiService.deleteSupplier(supplierId).subscribe({
        next:(res:any) =>{
          if (res.status === 200) {
            this.showMessage("Supplier deleted successfully")
            this.getSuppliers(); //reload the category
          }
        },
        error:(error) =>{
          this.showMessage(error?.error?.message || error?.message || "Unable to Delete Supplier" + error)
        }
      })
    }
  }

  showMessage(message: string) {
    this.message = message;
    setTimeout(() => {
      this.message = '';
    }, 4000);
  }
}