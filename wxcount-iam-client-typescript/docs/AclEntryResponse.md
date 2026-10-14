# AclEntryResponse

## Properties

Name | Type
------------ | -------------
`isDenied` | boolean
`resourceId` | string
`resourceType` | string
`roleCode` | string
`roleId` | string
`roleName` | string
`scopeResourceId` | string
`scopeResourceType` | string
`source` | string
`sourceTeamId` | string
`subjectId` | string
`subjectType` | string

## Example

```typescript
import type { AclEntryResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "isDenied": null,
  "resourceId": null,
  "resourceType": null,
  "roleCode": null,
  "roleId": null,
  "roleName": null,
  "scopeResourceId": null,
  "scopeResourceType": null,
  "source": null,
  "sourceTeamId": null,
  "subjectId": null,
  "subjectType": null,
} satisfies AclEntryResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as AclEntryResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
