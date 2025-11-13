import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../service/api.service';
import { ActivatedRoute, Router } from '@angular/router';

@Component({
    selector: 'app-add-edit-product',
    imports: [FormsModule, CommonModule],
    templateUrl: './add-edit-product.component.html',
    styleUrl: './add-edit-product.component.css'
})
export class AddEditProductComponent implements OnInit {
    constructor(
        private apiService: ApiService,
        private route: ActivatedRoute,
        private router: Router
    ){}

    productId: string | null = null
    name: string = ''
    price: number | null = null
    stockQuantity: number | null = null
    categoryId: number | null = null 
    
    isEditing: boolean = false
    categories: any[] = []
    message: string = ''


    ngOnInit(): void {
        this.productId = this.route.snapshot.paramMap.get('productId');
        this.fetchCategories();
        if (this.productId) {
            this.isEditing = true;
            this.fetchProductById(this.productId)
        }
    }


    //GET ALL CATEGORIES
    fetchCategories():void{
        this.apiService.getAllCategory().subscribe({
            next:(res:any) =>{
                if (res.status === 200) {
                    this.categories = res.categories
                }
            },
            error:(error) =>{
                this.showMessage(error?.error?.message || error?.message || "Unable to get all categories" + error)
            }})
    }


    //GET CATEGORY BY ID
    fetchProductById(productId: string):void{
        this.apiService.getProductById(productId).subscribe({
            next:(res:any) =>{
                if (res.status === 200) {
                    const product = res.product;
                    this.name = product.name;
                    this.price = product.price;
                    this.stockQuantity = product.stockQuantity;
                    this.categoryId = product.categoryId;
                    
                }else{
                    this.showMessage(res.message);
                }
            },
            error:(error) =>{
                this.showMessage(error?.error?.message || error?.message || "Unable to get product by ID" + error)
            }})
    }

    handleSubmit(event : Event):void{
        event.preventDefault()
        
        const productData: any = {
            name: this.name,
            price: this.price,
            stockQuantity: this.stockQuantity,
            categoryId: this.categoryId
        };

        if (this.isEditing) {
            
            productData.productId = parseInt(this.productId!, 10); 
            
            
            this.apiService.updateProduct(productData).subscribe({
                next:(res:any) =>{
                    if (res.status === 200) {
                        
                        this.showMessage("Product updated successfully");
                        setTimeout(() => {
                        this.router.navigate(['/product']);
                        }, 2000);

                    }
                },
                error:(error) =>{
                    this.showMessage(error?.error?.message || error?.message || "Unable to update product" + error)
                }})
        }else{
            this.apiService.addProduct(productData).subscribe({
                next:(res:any) =>{
                    if (res.status === 200) {
                        this.showMessage("Product Saved successfully")
                        this.router.navigate(['/product'])
                    }
                },
                error:(error) =>{
                    this.showMessage(error?.error?.message || error?.message || "Unable to save product" + error)
                }})
        }
    }


    showMessage(message:string){
        this.message = message;
        setTimeout(() =>{
            this.message = ''
        }, 4000)
    }
}
