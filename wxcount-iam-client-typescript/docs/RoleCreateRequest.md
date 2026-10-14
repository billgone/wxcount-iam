# RoleCreateRequest

## Properties

Name | Type
------------ | -------------
`code` | string
`description` | string
`isSuper` | boolean
`name` | string
`ownerTeamId` | string
`permissionCodes` | Set&lt;string&gt;

## Example

```typescript
import type { RoleCreateRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "code": null,
  "description": null,
  "isSuper": null,
  "name": null,
  "ownerTeamId": null,
  "permissionCodes": null,
} satisfies RoleCreateRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as RoleCreateRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
