#!/usr/bin/env bash
set -euo pipefail

# Build-only placeholders. They are not credentials and must never target real services.
cat > secrets.keystore <<'PROPERTIES'
STORE_FILE=ci-unused-release-key.jks
STORE_PASS=not-used-in-ci
KEY_ALIAS=not-used-in-ci
KEY_PASS=not-used-in-ci
GOOGLE_CLIENT_ID=not-used.apps.example.test
GOOGLE_MAPS_KEY=not-a-real-google-maps-key
PROPERTIES
touch ci-unused-release-key.jks

mkdir -p app
cat > app/google-services.json <<'JSON'
{
  "project_info": {
    "project_number": "123456789000",
    "project_id": "demo-wandertrack-ci",
    "storage_bucket": "demo-wandertrack-ci.appspot.com"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "1:123456789000:android:0123456789abcdef",
        "android_client_info": {
          "package_name": "com.carlosjimz87.wandertrack"
        }
      },
      "api_key": [
        { "current_key": "AIzaAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA" }
      ]
    }
  ],
  "configuration_version": "1"
}
JSON
