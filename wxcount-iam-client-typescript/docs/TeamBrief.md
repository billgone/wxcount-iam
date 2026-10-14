# TeamBrief

## Properties

Name | Type
------------ | -------------
`isPrimary` | boolean
`positionCode` | string
`teamCode` | string
`teamId` | string

## Example

```typescript
import type { TeamBrief } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "isPrimary": null,
  "positionCode": null,
  "teamCode": null,
  "teamId": null,
} satisfies TeamBrief

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as TeamBrief
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
