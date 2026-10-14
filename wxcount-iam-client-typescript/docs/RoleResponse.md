# RoleResponse

## Properties

Name | Type
------------ | -------------
`code` | string
`description` | string
`id` | string
`isBuiltin` | boolean
`isSuper` | boolean
`name` | string
`ownerTeamId` | string
`permissionCodes` | Set&lt;string&gt;

## Example

```typescript
import type { RoleResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "code": null,
  "description": null,
  "id": null,
  "isBuiltin": null,
  "isSuper": null,
  "name": null,
  "ownerTeamId": null,
  "permissionCodes": null,
} satisfies RoleResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as RoleResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
