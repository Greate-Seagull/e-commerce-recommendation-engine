package com.uit.e_commerce_recommendation_engine.product.application.query;

import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.CursorSupplier;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.JpaSummarizedProduct;

public interface CursoredSummarizedProduct extends JpaSummarizedProduct, CursorSupplier {
}
