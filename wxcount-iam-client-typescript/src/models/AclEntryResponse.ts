/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface AclEntryResponse {

    isDenied?: boolean;

    resourceId?: string;

    resourceType?: string;

    roleCode?: string;

    roleId?: string;

    roleName?: string;

    scopeResourceId?: string;

    scopeResourceType?: string;

    source?: AclEntryResponseSourceEnum;

    sourceTeamId?: string;

    subjectId?: string;

    subjectType?: string;
}

export const AclEntryResponseSourceEnum = {
    Direct: 'DIRECT',
    Inherited: 'INHERITED',
    Scope: 'SCOPE'
} as const;
export type AclEntryResponseSourceEnum = typeof AclEntryResponseSourceEnum[keyof typeof AclEntryResponseSourceEnum];

export function instanceOfAclEntryResponse(value: object): value is AclEntryResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function AclEntryResponseFromJSON(json: any): AclEntryResponse {
    return AclEntryResponseFromJSONTyped(json, false);
}

export function AclEntryResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): AclEntryResponse {
    if (json == null) {
        return json;
    }
    return {

        'isDenied': json['isDenied'] == null ? undefined : json['isDenied'],
        'resourceId': json['resourceId'] == null ? undefined : json['resourceId'],
        'resourceType': json['resourceType'] == null ? undefined : json['resourceType'],
        'roleCode': json['roleCode'] == null ? undefined : json['roleCode'],
        'roleId': json['roleId'] == null ? undefined : json['roleId'],
        'roleName': json['roleName'] == null ? undefined : json['roleName'],
        'scopeResourceId': json['scopeResourceId'] == null ? undefined : json['scopeResourceId'],
        'scopeResourceType': json['scopeResourceType'] == null ? undefined : json['scopeResourceType'],
        'source': json['source'] == null ? undefined : json['source'],
        'sourceTeamId': json['sourceTeamId'] == null ? undefined : json['sourceTeamId'],
        'subjectId': json['subjectId'] == null ? undefined : json['subjectId'],
        'subjectType': json['subjectType'] == null ? undefined : json['subjectType'],
    };
}

export function AclEntryResponseToJSON(json: any): AclEntryResponse {
    return AclEntryResponseToJSONTyped(json, false);
}

export function AclEntryResponseToJSONTyped(value?: AclEntryResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'isDenied': value['isDenied'],
        'resourceId': value['resourceId'],
        'resourceType': value['resourceType'],
        'roleCode': value['roleCode'],
        'roleId': value['roleId'],
        'roleName': value['roleName'],
        'scopeResourceId': value['scopeResourceId'],
        'scopeResourceType': value['scopeResourceType'],
        'source': value['source'],
        'sourceTeamId': value['sourceTeamId'],
        'subjectId': value['subjectId'],
        'subjectType': value['subjectType'],
    };
}
