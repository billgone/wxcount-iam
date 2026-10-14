/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface AclBatchOperation {

    operation: string;

    resourceId: string;

    resourceType: string;

    roleId?: string;

    scopeResourceId: string;

    scopeResourceType: string;

    subjectId: string;

    subjectType: string;
}

export function instanceOfAclBatchOperation(value: object): value is AclBatchOperation {
    const v = value as Record<string, unknown>;
    if (!('operation' in value) || v['operation'] === undefined) return false;
    if (!('resourceId' in value) || v['resourceId'] === undefined) return false;
    if (!('resourceType' in value) || v['resourceType'] === undefined) return false;
    if (!('scopeResourceId' in value) || v['scopeResourceId'] === undefined) return false;
    if (!('scopeResourceType' in value) || v['scopeResourceType'] === undefined) return false;
    if (!('subjectId' in value) || v['subjectId'] === undefined) return false;
    if (!('subjectType' in value) || v['subjectType'] === undefined) return false;
    return true;
}

export function AclBatchOperationFromJSON(json: any): AclBatchOperation {
    return AclBatchOperationFromJSONTyped(json, false);
}

export function AclBatchOperationFromJSONTyped(json: any, ignoreDiscriminator: boolean): AclBatchOperation {
    if (json == null) {
        return json;
    }
    return {

        'operation': json['operation'],
        'resourceId': json['resourceId'],
        'resourceType': json['resourceType'],
        'roleId': json['roleId'] == null ? undefined : json['roleId'],
        'scopeResourceId': json['scopeResourceId'],
        'scopeResourceType': json['scopeResourceType'],
        'subjectId': json['subjectId'],
        'subjectType': json['subjectType'],
    };
}

export function AclBatchOperationToJSON(json: any): AclBatchOperation {
    return AclBatchOperationToJSONTyped(json, false);
}

export function AclBatchOperationToJSONTyped(value?: AclBatchOperation | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'operation': value['operation'],
        'resourceId': value['resourceId'],
        'resourceType': value['resourceType'],
        'roleId': value['roleId'],
        'scopeResourceId': value['scopeResourceId'],
        'scopeResourceType': value['scopeResourceType'],
        'subjectId': value['subjectId'],
        'subjectType': value['subjectType'],
    };
}
