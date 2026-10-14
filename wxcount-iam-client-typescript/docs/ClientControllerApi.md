# ClientControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**listOauth2Clients**](ClientControllerApi.md#listoauth2clients) | **GET** /api/iam/oauth2-clients |  |

## listOauth2Clients

> Array&lt;ClientListResponse&gt; listOauth2Clients()

### Example

```ts
import {
  Configuration,
  ClientControllerApi,
} from '@wxcount/iam-client';
import type { ListOauth2ClientsRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new ClientControllerApi();

  try {
    const data = await api.listOauth2Clients();
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters

This endpoint does not need any parameter.

### Return type

[**Array&lt;ClientListResponse&gt;**](ClientListResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
