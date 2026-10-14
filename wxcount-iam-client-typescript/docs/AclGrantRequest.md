# AclGrantRequest

## Properties

Name | Type
------------ | -------------
`resourceId` | string
`resourceType` | string
`roleId` | string
`scopeResourceId` | string
`scopeResourceType` | string
`subjectId` | string
`subjectType` | string

## Example

```typescript
import type { AclGrantRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "resourceId": null,
  "resourceType": null,
  "roleId": null,
  "scopeResourceId": null,
  "scopeResourceType": null,
  "subjectId": null,
  "subjectType": null,
} satisfies AclGrantRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as AclGrantRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
