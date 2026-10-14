# AclResolveResponse

## Properties

Name | Type
------------ | -------------
`permissions` | Set&lt;string&gt;
`resourceId` | string
`resourceType` | string
`subjectId` | string
`subjectType` | string

## Example

```typescript
import type { AclResolveResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "permissions": null,
  "resourceId": null,
  "resourceType": null,
  "subjectId": null,
  "subjectType": null,
} satisfies AclResolveResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as AclResolveResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
