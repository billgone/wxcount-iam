# UserControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**deleteUser**](UserControllerApi.md#deleteuser) | **DELETE** /api/iam/users/{id} |  |
| [**get2**](UserControllerApi.md#get2) | **GET** /api/iam/users/{id} |  |
| [**inviteAccept**](UserControllerApi.md#inviteacceptoperation) | **POST** /api/iam/users/invite/accept |  |
| [**inviteEndpoint**](UserControllerApi.md#inviteendpoint) | **POST** /api/iam/users/invite |  |
| [**list2**](UserControllerApi.md#list2) | **GET** /api/iam/users |  |
| [**myPermissions**](UserControllerApi.md#mypermissions) | **GET** /api/iam/users/me/permissions |  |
| [**registerEndpoint**](UserControllerApi.md#registerendpoint) | **POST** /api/iam/register |  |
| [**resetPasswordEndpoint**](UserControllerApi.md#resetpasswordendpoint) | **POST** /api/iam/users/{id}/reset-password |  |
| [**updateStatus**](UserControllerApi.md#updatestatus) | **PUT** /api/iam/users/{id}/status |  |
| [**userinfo**](UserControllerApi.md#userinfo) | **GET** /api/iam/userinfo |  |

## deleteUser

> deleteUser(id)

### Example

```ts
import {
  Configuration,
  UserControllerApi,
} from '@wxcount/iam-client';
import type { DeleteUserRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new UserControllerApi();

  const body = {
    // string
    id: id_example,
  } satisfies DeleteUserRequest;

  try {
    const data = await api.deleteUser(body);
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
| **id** | `string` |  | [Defaults to `undefined`] |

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

## get2

> UserDirectoryResponse get2(id)

### Example

```ts
import {
  Configuration,
  UserControllerApi,
} from '@wxcount/iam-client';
import type { Get2Request } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new UserControllerApi();

  const body = {
    // string
    id: id_example,
  } satisfies Get2Request;

  try {
    const data = await api.get2(body);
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
| **id** | `string` |  | [Defaults to `undefined`] |

### Return type

[**UserDirectoryResponse**](UserDirectoryResponse.md)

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

## inviteAccept

> RegisterResponse inviteAccept(inviteAcceptRequest)

### Example

```ts
import {
  Configuration,
  UserControllerApi,
} from '@wxcount/iam-client';
import type { InviteAcceptOperationRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new UserControllerApi();

  const body = {
    // InviteAcceptRequest
    inviteAcceptRequest: ...,
  } satisfies InviteAcceptOperationRequest;

  try {
    const data = await api.inviteAccept(body);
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
| **inviteAcceptRequest** | [InviteAcceptRequest](InviteAcceptRequest.md) |  | |

### Return type

[**RegisterResponse**](RegisterResponse.md)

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

## inviteEndpoint

> { [key: string]: string; } inviteEndpoint(inviteRequest)

### Example

```ts
import {
  Configuration,
  UserControllerApi,
} from '@wxcount/iam-client';
import type { InviteEndpointRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new UserControllerApi();

  const body = {
    // InviteRequest
    inviteRequest: ...,
  } satisfies InviteEndpointRequest;

  try {
    const data = await api.inviteEndpoint(body);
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
| **inviteRequest** | [InviteRequest](InviteRequest.md) |  | |

### Return type

**{ [key: string]: string; }**

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## list2

> PageResultUserDirectoryResponse list2(keyword, status, page, size)

### Example

```ts
import {
  Configuration,
  UserControllerApi,
} from '@wxcount/iam-client';
import type { List2Request } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new UserControllerApi();

  const body = {
    // string (optional)
    keyword: keyword_example,
    // 'active' | 'inactive' (optional)
    status: status_example,
    // number (optional)
    page: 56,
    // number (optional)
    size: 56,
  } satisfies List2Request;

  try {
    const data = await api.list2(body);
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
| **keyword** | `string` |  | [Optional] [Defaults to `undefined`] |
| **status** | `active`, `inactive` |  | [Optional] [Defaults to `undefined`] [Enum: active, inactive] |
| **page** | `number` |  | [Optional] [Defaults to `1`] |
| **size** | `number` |  | [Optional] [Defaults to `20`] |

### Return type

[**PageResultUserDirectoryResponse**](PageResultUserDirectoryResponse.md)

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

## myPermissions

> MyPermissionsResponse myPermissions()

### Example

```ts
import {
  Configuration,
  UserControllerApi,
} from '@wxcount/iam-client';
import type { MyPermissionsRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new UserControllerApi();

  try {
    const data = await api.myPermissions();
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

[**MyPermissionsResponse**](MyPermissionsResponse.md)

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

## registerEndpoint

> RegisterResponse registerEndpoint(registerRequest)

### Example

```ts
import {
  Configuration,
  UserControllerApi,
} from '@wxcount/iam-client';
import type { RegisterEndpointRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new UserControllerApi();

  const body = {
    // RegisterRequest
    registerRequest: ...,
  } satisfies RegisterEndpointRequest;

  try {
    const data = await api.registerEndpoint(body);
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
| **registerRequest** | [RegisterRequest](RegisterRequest.md) |  | |

### Return type

[**RegisterResponse**](RegisterResponse.md)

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

## resetPasswordEndpoint

> ResetPasswordResponse resetPasswordEndpoint(id)

### Example

```ts
import {
  Configuration,
  UserControllerApi,
} from '@wxcount/iam-client';
import type { ResetPasswordEndpointRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new UserControllerApi();

  const body = {
    // string
    id: id_example,
  } satisfies ResetPasswordEndpointRequest;

  try {
    const data = await api.resetPasswordEndpoint(body);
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
| **id** | `string` |  | [Defaults to `undefined`] |

### Return type

[**ResetPasswordResponse**](ResetPasswordResponse.md)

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

## updateStatus

> updateStatus(id, updateUserStatusRequest)

### Example

```ts
import {
  Configuration,
  UserControllerApi,
} from '@wxcount/iam-client';
import type { UpdateStatusRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new UserControllerApi();

  const body = {
    // string
    id: id_example,
    // UpdateUserStatusRequest
    updateUserStatusRequest: ...,
  } satisfies UpdateStatusRequest;

  try {
    const data = await api.updateStatus(body);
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
| **id** | `string` |  | [Defaults to `undefined`] |
| **updateUserStatusRequest** | [UpdateUserStatusRequest](UpdateUserStatusRequest.md) |  | |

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

## userinfo

> UserInfoResponse userinfo()

### Example

```ts
import {
  Configuration,
  UserControllerApi,
} from '@wxcount/iam-client';
import type { UserinfoRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new UserControllerApi();

  try {
    const data = await api.userinfo();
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

[**UserInfoResponse**](UserInfoResponse.md)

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
