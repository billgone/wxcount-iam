/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface AclDenyRequest {

    resourceId: string;

    resourceType: string;

    scopeResourceId: string;

    scopeResourceType: string;

    subjectId: string;

    subjectType: string;
}

export function instanceOfAclDenyRequest(value: object): value is AclDenyRequest {
    const v = value as Record<string, unknown>;
    if (!('resourceId' in value) || v['resourceId'] === undefined) return false;
    if (!('resourceType' in value) || v['resourceType'] === undefined) return false;
    if (!('scopeResourceId' in value) || v['scopeResourceId'] === undefined) return false;
    if (!('scopeResourceType' in value) || v['scopeResourceType'] === undefined) return false;
    if (!('subjectId' in value) || v['subjectId'] === undefined) return false;
    if (!('subjectType' in value) || v['subjectType'] === undefined) return false;
    return true;
}

export function AclDenyRequestFromJSON(json: any): AclDenyRequest {
    return AclDenyRequestFromJSONTyped(json, false);
}

export function AclDenyRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): AclDenyRequest {
    if (json == null) {
        return json;
    }
    return {

        'resourceId': json['resourceId'],
        'resourceType': json['resourceType'],
        'scopeResourceId': json['scopeResourceId'],
        'scopeResourceType': json['scopeResourceType'],
        'subjectId': json['subjectId'],
        'subjectType': json['subjectType'],
    };
}

export function AclDenyRequestToJSON(json: any): AclDenyRequest {
    return AclDenyRequestToJSONTyped(json, false);
}

export function AclDenyRequestToJSONTyped(value?: AclDenyRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'resourceId': value['resourceId'],
        'resourceType': value['resourceType'],
        'scopeResourceId': value['scopeResourceId'],
        'scopeResourceType': value['scopeResourceType'],
        'subjectId': value['subjectId'],
        'subjectType': value['subjectType'],
    };
}
