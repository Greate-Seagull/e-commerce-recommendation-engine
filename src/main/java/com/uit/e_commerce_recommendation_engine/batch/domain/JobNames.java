package com.uit.e_commerce_recommendation_engine.batch.domain;

public enum JobNames {
    SYNC_SURROGATE_ACCOUNT_IDS(),
    SYNC_SURROGATE_PRODUCT_IDS(),
    MATERIALIZE_CHECKOUTS(),
    HYDRATE_RECOMMENDATIONS(),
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
