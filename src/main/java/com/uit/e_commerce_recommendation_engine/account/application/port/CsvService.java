package com.uit.e_commerce_recommendation_engine.account.application.port;

import com.uit.e_commerce_recommendation_engine.account.presentation.view.AccountUpload;

import java.io.InputStream;
import java.util.List;

public interface CsvService {
    List<AccountUpload> toAccountUpload(InputStream inputStream);
}
