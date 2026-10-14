/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface AclResolveResponse {

    permissions?: Set<string>;

    resourceId?: string;

    resourceType?: string;

    subjectId?: string;

    subjectType?: string;
}

export function instanceOfAclResolveResponse(value: object): value is AclResolveResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function AclResolveResponseFromJSON(json: any): AclResolveResponse {
    return AclResolveResponseFromJSONTyped(json, false);
}

export function AclResolveResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): AclResolveResponse {
    if (json == null) {
        return json;
    }
    return {

        'permissions': json['permissions'] == null ? undefined : new Set(json['permissions']),
        'resourceId': json['resourceId'] == null ? undefined : json['resourceId'],
        'resourceType': json['resourceType'] == null ? undefined : json['resourceType'],
        'subjectId': json['subjectId'] == null ? undefined : json['subjectId'],
        'subjectType': json['subjectType'] == null ? undefined : json['subjectType'],
    };
}

export function AclResolveResponseToJSON(json: any): AclResolveResponse {
    return AclResolveResponseToJSONTyped(json, false);
}

export function AclResolveResponseToJSONTyped(value?: AclResolveResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'permissions': value['permissions'] == null ? undefined : Array.from(value['permissions'] as Set<any>),
        'resourceId': value['resourceId'],
        'resourceType': value['resourceType'],
        'subjectId': value['subjectId'],
        'subjectType': value['subjectType'],
    };
}
