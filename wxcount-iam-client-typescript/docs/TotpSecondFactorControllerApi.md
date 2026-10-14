# TotpSecondFactorControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**verify**](TotpSecondFactorControllerApi.md#verify) | **POST** /idp/api/login/totp |  |

## verify

> verify(totpSecondFactorRequest)

### Example

```ts
import {
  Configuration,
  TotpSecondFactorControllerApi,
} from '@wxcount/iam-client';
import type { VerifyRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TotpSecondFactorControllerApi();

  const body = {
    // TotpSecondFactorRequest
    totpSecondFactorRequest: ...,
  } satisfies VerifyRequest;

  try {
    const data = await api.verify(body);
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
| **totpSecondFactorRequest** | [TotpSecondFactorRequest](TotpSecondFactorRequest.md) |  | |

### Return type

`void` (Empty response body)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: Not defined

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
