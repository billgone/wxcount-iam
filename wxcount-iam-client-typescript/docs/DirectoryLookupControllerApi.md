# DirectoryLookupControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**findTenant**](DirectoryLookupControllerApi.md#findtenant) | **GET** /api/iam/tenants/{code} |  |
| [**findUsersByIds**](DirectoryLookupControllerApi.md#findusersbyids) | **GET** /api/iam/users/by-ids |  |
| [**listTenantUsers**](DirectoryLookupControllerApi.md#listtenantusers) | **GET** /api/iam/tenants/{tenantCode}/users |  |
| [**listTenants**](DirectoryLookupControllerApi.md#listtenants) | **GET** /api/iam/tenants |  |

## findTenant

> TenantView findTenant(code)

### Example

```ts
import {
  Configuration,
  DirectoryLookupControllerApi,
} from '@wxcount/iam-client';
import type { FindTenantRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new DirectoryLookupControllerApi();

  const body = {
    // string
    code: code_example,
  } satisfies FindTenantRequest;

  try {
    const data = await api.findTenant(body);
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

[**TenantView**](TenantView.md)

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

## findUsersByIds

> Array&lt;UserDirectoryResponse&gt; findUsersByIds(tenantCode, ids)

### Example

```ts
import {
  Configuration,
  DirectoryLookupControllerApi,
} from '@wxcount/iam-client';
import type { FindUsersByIdsRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new DirectoryLookupControllerApi();

  const body = {
    // string
    tenantCode: tenantCode_example,
    // Array<string>
    ids: ...,
  } satisfies FindUsersByIdsRequest;

  try {
    const data = await api.findUsersByIds(body);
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
| **tenantCode** | `string` |  | [Defaults to `undefined`] |
| **ids** | `Array<string>` |  | |

### Return type

[**Array&lt;UserDirectoryResponse&gt;**](UserDirectoryResponse.md)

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

## listTenantUsers

> Array&lt;UserDirectoryResponse&gt; listTenantUsers(tenantCode)

### Example

```ts
import {
  Configuration,
  DirectoryLookupControllerApi,
} from '@wxcount/iam-client';
import type { ListTenantUsersRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new DirectoryLookupControllerApi();

  const body = {
    // string
    tenantCode: tenantCode_example,
  } satisfies ListTenantUsersRequest;

  try {
    const data = await api.listTenantUsers(body);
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
| **tenantCode** | `string` |  | [Defaults to `undefined`] |

### Return type

[**Array&lt;UserDirectoryResponse&gt;**](UserDirectoryResponse.md)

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

## listTenants

> Array&lt;TenantView&gt; listTenants()

### Example

```ts
import {
  Configuration,
  DirectoryLookupControllerApi,
} from '@wxcount/iam-client';
import type { ListTenantsRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new DirectoryLookupControllerApi();

  try {
    const data = await api.listTenants();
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

[**Array&lt;TenantView&gt;**](TenantView.md)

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
