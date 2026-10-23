# PlatformAdminControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**create1**](PlatformAdminControllerApi.md#create1) | **POST** /api/platform/admins |  |
| [**disable1**](PlatformAdminControllerApi.md#disable1) | **POST** /api/platform/admins/{id}/disable |  |
| [**enable1**](PlatformAdminControllerApi.md#enable1) | **POST** /api/platform/admins/{id}/enable |  |
| [**list1**](PlatformAdminControllerApi.md#list1) | **GET** /api/platform/admins |  |
| [**resetPassword**](PlatformAdminControllerApi.md#resetpasswordoperation) | **POST** /api/platform/admins/{id}/password/reset |  |

## create1

> AdminResponse create1(createAdminRequest)

### Example

```ts
import {
  Configuration,
  PlatformAdminControllerApi,
} from '@wxcount/iam-client';
import type { Create1Request } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformAdminControllerApi();

  const body = {
    // CreateAdminRequest
    createAdminRequest: ...,
  } satisfies Create1Request;

  try {
    const data = await api.create1(body);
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
| **createAdminRequest** | [CreateAdminRequest](CreateAdminRequest.md) |  | |

### Return type

[**AdminResponse**](AdminResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Created |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## disable1

> disable1(id)

### Example

```ts
import {
  Configuration,
  PlatformAdminControllerApi,
} from '@wxcount/iam-client';
import type { Disable1Request } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformAdminControllerApi();

  const body = {
    // number
    id: 789,
  } satisfies Disable1Request;

  try {
    const data = await api.disable1(body);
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
| **id** | `number` |  | [Defaults to `undefined`] |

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

## enable1

> enable1(id)

### Example

```ts
import {
  Configuration,
  PlatformAdminControllerApi,
} from '@wxcount/iam-client';
import type { Enable1Request } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformAdminControllerApi();

  const body = {
    // number
    id: 789,
  } satisfies Enable1Request;

  try {
    const data = await api.enable1(body);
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
| **id** | `number` |  | [Defaults to `undefined`] |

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

## list1

> Array&lt;AdminResponse&gt; list1()

### Example

```ts
import {
  Configuration,
  PlatformAdminControllerApi,
} from '@wxcount/iam-client';
import type { List1Request } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformAdminControllerApi();

  try {
    const data = await api.list1();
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

[**Array&lt;AdminResponse&gt;**](AdminResponse.md)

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

## resetPassword

> resetPassword(id, resetPasswordRequest)

### Example

```ts
import {
  Configuration,
  PlatformAdminControllerApi,
} from '@wxcount/iam-client';
import type { ResetPasswordOperationRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformAdminControllerApi();

  const body = {
    // number
    id: 789,
    // ResetPasswordRequest
    resetPasswordRequest: ...,
  } satisfies ResetPasswordOperationRequest;

  try {
    const data = await api.resetPassword(body);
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
| **id** | `number` |  | [Defaults to `undefined`] |
| **resetPasswordRequest** | [ResetPasswordRequest](ResetPasswordRequest.md) |  | |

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
| **204** | No Content |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
