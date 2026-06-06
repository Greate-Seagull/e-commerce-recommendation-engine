package com.uit.web_server.batch.domain;

public enum JobNames {
    REFRESH_COLLABORATIVE_SCORES(),
    VECTORIZE_PRODUCTS(),
    UPLOAD_ACCOUNTS();
    private final String normalizedName;

    JobNames() {
        this.normalizedName = this.name().replace('_', '-').toLowerCase();
    }

    @Override
    public String toString() {
        return this.normalizedName;
    }

    public String getJobName() {
        return this.name() + "-job";
    }

    public String getStepName() {
        return this.name() + "-step";
    }

    public String getTaskletName() {
        return this.name() + "-tasklet";
    }


}
