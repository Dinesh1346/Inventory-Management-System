import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../service/api.service';
import { Router } from '@angular/router'; // 1. Import Router

@Component({
    selector: 'app-sell',
    // You may need to add standalone: true, if using standalone components
    imports: [CommonModule, FormsModule],
    templateUrl: './sell.component.html',
    styleUrl: './sell.component.css'
})
export class SellComponent implements OnInit {

  // 2. Inject Router
  constructor(private apiService: ApiService, private router: Router){}


  products: any[] = []
  productId:string = ''
  description:string = ''
  quantity:string = ''
  message:string = ''



  ngOnInit(): void {
    this.fetchProducts();
  }

  fetchProducts():void{
    this.apiService.getAllProducts().subscribe({
      next: (res: any) => {
        if (res.status === 200) {
          this.products = res.products;
        }
      },
      error: (error) => {
        this.showMessage(
          error?.error?.message ||
            error?.message ||
            'Unable to get Products' + error
        );
      },
    });

  }

  //Handle form submission
  handleSubmit():void{
    if (!this.productId || !this.quantity || !this.description) {
      this.showMessage("Please fill all fields")
      return;
    }
    const body = {
      productId: this.productId,
      quantity:  parseInt(this.quantity, 10),
      description: this.description
    }

    this.apiService.sellProduct(body).subscribe({
      next: (res: any) => {
        if (res.status === 200) {
          this.showMessage(res.message)

            setTimeout(() => {
                this.router.navigate(['/transaction']);
            }, 3000); 
            
        }
      },
      error: (error) => {
        this.showMessage(
          error?.error?.message ||
            error?.message ||
            'Unable to sell a product' + error
        );
      },
    })

  }

  



  



  showMessage(message: string) {
    this.message = message;
    setTimeout(() => {
      this.message = '';
    }, 4000);
  }
}