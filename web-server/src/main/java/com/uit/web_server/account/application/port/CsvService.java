package com.uit.web_server.account.application.port;

import com.uit.web_server.account.presentation.view.AccountUpload;

import java.io.InputStream;
import java.util.List;

public interface CsvService {
    List<AccountUpload> toAccountUpload(InputStream inputStream);
}
