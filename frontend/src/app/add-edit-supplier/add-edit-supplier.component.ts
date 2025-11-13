import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../service/api.service';

@Component({
    selector: 'app-add-edit-supplier',
    imports: [FormsModule, CommonModule],
    templateUrl: './add-edit-supplier.component.html',
    styleUrl: './add-edit-supplier.component.css'
})
export class AddEditSupplierComponent implements OnInit {
  constructor(private apiService: ApiService, private router: Router) {}
  message: string = '';
  isEditing: boolean = false;
  supplierId: string | null = null;


  ngOnInit(): void {
    this.supplierId = this.router.url.split('/')[2]; //extracting supplier id from url
    if (this.supplierId) {
      this.isEditing = true;
      this.fetchSupplier();
    }
  }

  formData: any = {
  name: '',
  address: '',
  email: '',
  mobileNumber: '',
};

fetchSupplier(): void {
  this.apiService.getSupplierById(this.supplierId!).subscribe({
    next: (res: any) => {
      if (res.status === 200) {
        this.formData = {
          name: res.supplier.name,
          address: res.supplier.address,
          email: res.supplier.email,
          mobileNumber: res.supplier.mobileNumber,
        };
      }
    },
    error: (error) => {
      this.showMessage(
        error?.error?.message ||
          error?.message ||
          'Unable to get supplier by id' + error
      );
    },
  });
}

  // HANDLE FORM SUBMISSION
  handleSubmit() {
  if (
    !this.formData.name ||
    !this.formData.address ||
    !this.formData.email ||
    !this.formData.mobileNumber
  ) {
    this.showMessage('All fields are required');
    return;
  }

  const supplierData = {
    name: this.formData.name,
    address: this.formData.address,
    email: this.formData.email,
    mobileNumber: this.formData.mobileNumber,
  };

  if (this.isEditing) {
    this.apiService.updateSupplier(this.supplierId!, supplierData).subscribe({
      next: (res: any) => {
        if (res.status === 200) {
          this.showMessage('Supplier updated successfully');
          
        setTimeout(() => {
          this.router.navigate(['/supplier']);
        }, 2000); 

        }
      },
      error: (error) => {
        this.showMessage(
          error?.error?.message ||
            error?.message ||
            'Unable to edit supplier' + error
        );
      },
    });
  } else {
    this.apiService.addSupplier(supplierData).subscribe({
      next: (res: any) => {
        if (res.status === 200) {
          this.showMessage('Supplier Added successfully');
          
        setTimeout(() => {
          this.router.navigate(['/supplier']);
        }, 2000);  

        }
      },
      error: (error) => {
        this.showMessage(
          error?.error?.message ||
            error?.message ||
            'Unable to Add supplier' + error
        );
      },
    });
  }
}







  showMessage(message: string) {
    this.message = message;
    setTimeout(() => {
      this.message = '';
    }, 4000);
  }
}
