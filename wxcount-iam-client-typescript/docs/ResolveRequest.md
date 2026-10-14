# ResolveRequest

## Properties

Name | Type
------------ | -------------
`permission` | string
`resourceId` | string
`resourceType` | string
`scopeResourceId` | string
`scopeResourceType` | string
`subjectUserId` | string
`tenantCode` | string

## Example

```typescript
import type { ResolveRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "permission": null,
  "resourceId": null,
  "resourceType": null,
  "scopeResourceId": null,
  "scopeResourceType": null,
  "subjectUserId": null,
  "tenantCode": null,
} satisfies ResolveRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as ResolveRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
