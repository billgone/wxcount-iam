# PlatformTenantLifecycleControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**deprovision**](PlatformTenantLifecycleControllerApi.md#deprovision) | **DELETE** /api/platform/tenants/{code} |  |
| [**disable**](PlatformTenantLifecycleControllerApi.md#disable) | **PUT** /api/platform/tenants/{code}/disable |  |
| [**enable**](PlatformTenantLifecycleControllerApi.md#enable) | **PUT** /api/platform/tenants/{code}/enable |  |

## deprovision

> TenantLifecycleResponse deprovision(code)

### Example

```ts
import {
  Configuration,
  PlatformTenantLifecycleControllerApi,
} from '@wxcount/iam-client';
import type { DeprovisionRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformTenantLifecycleControllerApi();

  const body = {
    // string
    code: code_example,
  } satisfies DeprovisionRequest;

  try {
    const data = await api.deprovision(body);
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
| **code** | `string` |  | [Defaults to `undefined`] |

### Return type

[**TenantLifecycleResponse**](TenantLifecycleResponse.md)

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

## disable

> disable(code)

### Example

```ts
import {
  Configuration,
  PlatformTenantLifecycleControllerApi,
} from '@wxcount/iam-client';
import type { DisableRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformTenantLifecycleControllerApi();

  const body = {
    // string
    code: code_example,
  } satisfies DisableRequest;

  try {
    const data = await api.disable(body);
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
| **code** | `string` |  | [Defaults to `undefined`] |

### Return type

`void` (Empty response body)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: Not defined

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **204** | No Content |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## enable

> enable(code)

### Example

```ts
import {
  Configuration,
  PlatformTenantLifecycleControllerApi,
} from '@wxcount/iam-client';
import type { EnableRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformTenantLifecycleControllerApi();

  const body = {
    // string
    code: code_example,
  } satisfies EnableRequest;

  try {
    const data = await api.enable(body);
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
| **code** | `string` |  | [Defaults to `undefined`] |

### Return type

`void` (Empty response body)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: Not defined

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **204** | No Content |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
