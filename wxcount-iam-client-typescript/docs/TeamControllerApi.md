# TeamControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**_delete**](TeamControllerApi.md#_delete) | **DELETE** /api/iam/teams/{id} |  |
| [**addMemberEndpoint**](TeamControllerApi.md#addmemberendpoint) | **POST** /api/iam/teams/{id}/members |  |
| [**children**](TeamControllerApi.md#children) | **GET** /api/iam/teams/{id}/children |  |
| [**create1**](TeamControllerApi.md#create1) | **POST** /api/iam/teams |  |
| [**descendants**](TeamControllerApi.md#descendants) | **GET** /api/iam/teams/{id}/descendants |  |
| [**get**](TeamControllerApi.md#get) | **GET** /api/iam/teams/{id} |  |
| [**members**](TeamControllerApi.md#members) | **GET** /api/iam/teams/{id}/members |  |
| [**move**](TeamControllerApi.md#move) | **PUT** /api/iam/teams/{id}/move |  |
| [**removeMemberEndpoint**](TeamControllerApi.md#removememberendpoint) | **DELETE** /api/iam/teams/{id}/members/{userId} |  |
| [**setPrimaryEndpoint**](TeamControllerApi.md#setprimaryendpoint) | **PUT** /api/iam/teams/{id}/members/{userId}/primary |  |
| [**tree**](TeamControllerApi.md#tree) | **GET** /api/iam/teams/tree |  |
| [**update**](TeamControllerApi.md#update) | **PUT** /api/iam/teams/{id} |  |

## _delete

> _delete(id)

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { DeleteRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  const body = {
    // string
    id: id_example,
  } satisfies DeleteRequest;

  try {
    const data = await api._delete(body);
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

## addMemberEndpoint

> MemberResponse addMemberEndpoint(id, memberBindRequest)

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { AddMemberEndpointRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  const body = {
    // string
    id: id_example,
    // MemberBindRequest
    memberBindRequest: ...,
  } satisfies AddMemberEndpointRequest;

  try {
    const data = await api.addMemberEndpoint(body);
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
| **memberBindRequest** | [MemberBindRequest](MemberBindRequest.md) |  | |

### Return type

[**MemberResponse**](MemberResponse.md)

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

## children

> Array&lt;TeamResponse&gt; children(id)

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { ChildrenRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  const body = {
    // string
    id: id_example,
  } satisfies ChildrenRequest;

  try {
    const data = await api.children(body);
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

[**Array&lt;TeamResponse&gt;**](TeamResponse.md)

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

## create1

> TeamResponse create1(teamCreateRequest)

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { Create1Request } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  const body = {
    // TeamCreateRequest
    teamCreateRequest: ...,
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
| **teamCreateRequest** | [TeamCreateRequest](TeamCreateRequest.md) |  | |

### Return type

[**TeamResponse**](TeamResponse.md)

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

## descendants

> Array&lt;TeamResponse&gt; descendants(id)

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { DescendantsRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  const body = {
    // string
    id: id_example,
  } satisfies DescendantsRequest;

  try {
    const data = await api.descendants(body);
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

[**Array&lt;TeamResponse&gt;**](TeamResponse.md)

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

## get

> TeamResponse get(id)

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { GetRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  const body = {
    // string
    id: id_example,
  } satisfies GetRequest;

  try {
    const data = await api.get(body);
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

[**TeamResponse**](TeamResponse.md)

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

## members

> Array&lt;MemberResponse&gt; members(id)

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { MembersRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  const body = {
    // string
    id: id_example,
  } satisfies MembersRequest;

  try {
    const data = await api.members(body);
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

[**Array&lt;MemberResponse&gt;**](MemberResponse.md)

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

## move

> move(id, teamMoveRequest)

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { MoveRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  const body = {
    // string
    id: id_example,
    // TeamMoveRequest
    teamMoveRequest: ...,
  } satisfies MoveRequest;

  try {
    const data = await api.move(body);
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
| **teamMoveRequest** | [TeamMoveRequest](TeamMoveRequest.md) |  | |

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

## removeMemberEndpoint

> removeMemberEndpoint(id, userId)

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { RemoveMemberEndpointRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  const body = {
    // string
    id: id_example,
    // string
    userId: userId_example,
  } satisfies RemoveMemberEndpointRequest;

  try {
    const data = await api.removeMemberEndpoint(body);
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
| **userId** | `string` |  | [Defaults to `undefined`] |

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

## setPrimaryEndpoint

> setPrimaryEndpoint(id, userId)

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { SetPrimaryEndpointRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  const body = {
    // string
    id: id_example,
    // string
    userId: userId_example,
  } satisfies SetPrimaryEndpointRequest;

  try {
    const data = await api.setPrimaryEndpoint(body);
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
| **userId** | `string` |  | [Defaults to `undefined`] |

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

## tree

> Array&lt;TeamTreeNodeResponse&gt; tree()

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { TreeRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  try {
    const data = await api.tree();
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

[**Array&lt;TeamTreeNodeResponse&gt;**](TeamTreeNodeResponse.md)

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

## update

> TeamResponse update(id, teamUpdateRequest)

### Example

```ts
import {
  Configuration,
  TeamControllerApi,
} from '@wxcount/iam-client';
import type { UpdateRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new TeamControllerApi();

  const body = {
    // string
    id: id_example,
    // TeamUpdateRequest
    teamUpdateRequest: ...,
  } satisfies UpdateRequest;

  try {
    const data = await api.update(body);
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
| **teamUpdateRequest** | [TeamUpdateRequest](TeamUpdateRequest.md) |  | |

### Return type

[**TeamResponse**](TeamResponse.md)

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
