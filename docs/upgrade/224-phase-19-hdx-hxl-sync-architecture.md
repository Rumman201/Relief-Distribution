# 224 — Phase 19: UN OCHA HDX / HXL Data Synchronization Architecture

## 1. UN Humanitarian Data Exchange (HDX)
The UN OCHA HDX platform is the global clearinghouse for humanitarian disaster datasets. To enable seamless integration without requiring specialized database schemas, HDX utilizes the Humanitarian Exchange Language (HXL).

## 2. Standard 2-Row HXL CSV Format
`HdxDisasterDataSyncAdapter` structures relief datasets into the mandatory 2-row HXL header format:
1. **Row 1 (Human-Readable)**: `Record ID,District,Latitude,Longitude,Beneficiary Count,Relief Needed,Status,Lead Agency,Timestamp`
2. **Row 2 (HXL Hashtags)**: `#affected+id,#loc+district,#loc+lat,#loc+lon,#affected+casualty+num,#item+relief+needed,#status+distribution,#org+lead,#date+timestamp`
3. **Row 3+ (Data Rows)**: Escaped CSV data tokens.

## 3. Cryptographic Dataset Provenance
To ensure data integrity when synchronizing records across inter-agency field caches and satellite links, `HdxDisasterDataSyncAdapter.computeDatasetDigest()` generates a canonical SHA-256 fingerprint of all records in the batch. Any unauthorized modification, phantom record insertion, or transmission corruption is immediately detected by verifying the digest prior to database insertion.
