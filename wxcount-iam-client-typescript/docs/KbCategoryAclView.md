# KbCategoryAclView

## Properties

Name | Type
------------ | -------------
`effectiveOwnerTeamId` | string
`id` | number
`ownerTeamId` | string
`ownerUserId` | string
`path` | string

## Example

```typescript
import type { KbCategoryAclView } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "effectiveOwnerTeamId": null,
  "id": null,
  "ownerTeamId": null,
  "ownerUserId": null,
  "path": null,
} satisfies KbCategoryAclView

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as KbCategoryAclView
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
