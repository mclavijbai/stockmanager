package com.stockmanager.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "product_suppliers")
public class ProductSupplier {

    @EmbeddedId
    private ProductSupplierId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("productId")
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("supplierId")
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "supplier_reference", nullable = false)
    private String supplierReference;

    protected ProductSupplier() {
    }

    public ProductSupplier(Product product, Supplier supplier, String supplierReference) {
        this.id = new ProductSupplierId(product.getId(), supplier.getId());
        this.product = product;
        this.supplier = supplier;
        this.supplierReference = supplierReference;
    }

    public ProductSupplierId getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public String getSupplierReference() {
        return supplierReference;
    }

    public void setSupplierReference(String supplierReference) {
        this.supplierReference = supplierReference;
    }
}