# IdpBrandingControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**branding**](IdpBrandingControllerApi.md#branding) | **GET** /idp/api/branding |  |

## branding

> string branding(tenantCode)

### Example

```ts
import {
  Configuration,
  IdpBrandingControllerApi,
} from '@wxcount/iam-client';
import type { BrandingRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new IdpBrandingControllerApi();

  const body = {
    // string (optional)
    tenantCode: tenantCode_example,
  } satisfies BrandingRequest;

  try {
    const data = await api.branding(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters

| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **tenantCode** | `string` |  | [Optional] [Defaults to `undefined`] |

### Return type

**string**

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `*/*`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
