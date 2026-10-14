# UserInfoResponse

## Properties

Name | Type
------------ | -------------
`avatarUrl` | string
`displayName` | string
`ownerTeamId` | string
`primaryEmail` | string
`roles` | Array&lt;string&gt;
`status` | string
`userId` | string
`username` | string

## Example

```typescript
import type { UserInfoResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "avatarUrl": null,
  "displayName": null,
  "ownerTeamId": null,
  "primaryEmail": null,
  "roles": null,
  "status": null,
  "userId": null,
  "username": null,
} satisfies UserInfoResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as UserInfoResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
