# ResolveViewsRequest

## Properties

Name | Type
------------ | -------------
`subjectUserId` | string
`tenantCode` | string
`views` | [Array&lt;KbCategoryAclView&gt;](KbCategoryAclView.md)

## Example

```typescript
import type { ResolveViewsRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "subjectUserId": null,
  "tenantCode": null,
  "views": null,
} satisfies ResolveViewsRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as ResolveViewsRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
