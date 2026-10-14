/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface AclGrantRequest {

    resourceId: string;

    resourceType: string;

    roleId: string;

    scopeResourceId: string;

    scopeResourceType: string;

    subjectId: string;

    subjectType: string;
}

export function instanceOfAclGrantRequest(value: object): value is AclGrantRequest {
    const v = value as Record<string, unknown>;
    if (!('resourceId' in value) || v['resourceId'] === undefined) return false;
    if (!('resourceType' in value) || v['resourceType'] === undefined) return false;
    if (!('roleId' in value) || v['roleId'] === undefined) return false;
    if (!('scopeResourceId' in value) || v['scopeResourceId'] === undefined) return false;
    if (!('scopeResourceType' in value) || v['scopeResourceType'] === undefined) return false;
    if (!('subjectId' in value) || v['subjectId'] === undefined) return false;
    if (!('subjectType' in value) || v['subjectType'] === undefined) return false;
    return true;
}

export function AclGrantRequestFromJSON(json: any): AclGrantRequest {
    return AclGrantRequestFromJSONTyped(json, false);
}

export function AclGrantRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): AclGrantRequest {
    if (json == null) {
        return json;
    }
    return {

        'resourceId': json['resourceId'],
        'resourceType': json['resourceType'],
        'roleId': json['roleId'],
        'scopeResourceId': json['scopeResourceId'],
        'scopeResourceType': json['scopeResourceType'],
        'subjectId': json['subjectId'],
        'subjectType': json['subjectType'],
    };
}

export function AclGrantRequestToJSON(json: any): AclGrantRequest {
    return AclGrantRequestToJSONTyped(json, false);
}

export function AclGrantRequestToJSONTyped(value?: AclGrantRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'resourceId': value['resourceId'],
        'resourceType': value['resourceType'],
        'roleId': value['roleId'],
        'scopeResourceId': value['scopeResourceId'],
        'scopeResourceType': value['scopeResourceType'],
        'subjectId': value['subjectId'],
        'subjectType': value['subjectType'],
    };
}
