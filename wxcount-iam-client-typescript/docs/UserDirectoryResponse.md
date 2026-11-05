# UserDirectoryResponse

## Properties

Name | Type
------------ | -------------
`displayName` | string
`id` | string
`isAdmin` | boolean
`primaryEmail` | string
`roles` | Array&lt;string&gt;
`status` | string
`teams` | [Array&lt;TeamBrief&gt;](TeamBrief.md)
`username` | string

## Example

```typescript
import type { UserDirectoryResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "displayName": null,
  "id": null,
  "isAdmin": null,
  "primaryEmail": null,
  "roles": null,
  "status": null,
  "teams": null,
  "username": null,
} satisfies UserDirectoryResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as UserDirectoryResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
