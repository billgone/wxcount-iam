# PlatformAdminLoginControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**bindTotp**](PlatformAdminLoginControllerApi.md#bindtotpoperation) | **POST** /api/platform/totp/bind |  |
| [**changePassword**](PlatformAdminLoginControllerApi.md#changepasswordoperation) | **POST** /api/platform/password/change |  |
| [**setupTotp**](PlatformAdminLoginControllerApi.md#setuptotp) | **GET** /api/platform/totp/setup |  |

## bindTotp

> BindTotpResponse bindTotp(bindTotpRequest)

### Example

```ts
import {
  Configuration,
  PlatformAdminLoginControllerApi,
} from '@wxcount/iam-client';
import type { BindTotpOperationRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformAdminLoginControllerApi();

  const body = {
    // BindTotpRequest
    bindTotpRequest: ...,
  } satisfies BindTotpOperationRequest;

  try {
    const data = await api.bindTotp(body);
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
| **bindTotpRequest** | [BindTotpRequest](BindTotpRequest.md) |  | |

### Return type

[**BindTotpResponse**](BindTotpResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `*/*`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## changePassword

> changePassword(changePasswordRequest)

### Example

```ts
import {
  Configuration,
  PlatformAdminLoginControllerApi,
} from '@wxcount/iam-client';
import type { ChangePasswordOperationRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformAdminLoginControllerApi();

  const body = {
    // ChangePasswordRequest
    changePasswordRequest: ...,
  } satisfies ChangePasswordOperationRequest;

  try {
    const data = await api.changePassword(body);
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
| **changePasswordRequest** | [ChangePasswordRequest](ChangePasswordRequest.md) |  | |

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

## setupTotp

> TotpSetupResponse setupTotp()

### Example

```ts
import {
  Configuration,
  PlatformAdminLoginControllerApi,
} from '@wxcount/iam-client';
import type { SetupTotpRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformAdminLoginControllerApi();

  try {
    const data = await api.setupTotp();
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

[**TotpSetupResponse**](TotpSetupResponse.md)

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
