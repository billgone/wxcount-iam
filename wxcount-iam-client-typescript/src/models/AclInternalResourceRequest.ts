/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface AclInternalResourceRequest {

    resourceId: string;

    resourceType: string;

    tenantCode: string;
}

export function instanceOfAclInternalResourceRequest(value: object): value is AclInternalResourceRequest {
    const v = value as Record<string, unknown>;
    if (!('resourceId' in value) || v['resourceId'] === undefined) return false;
    if (!('resourceType' in value) || v['resourceType'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    return true;
}

export function AclInternalResourceRequestFromJSON(json: any): AclInternalResourceRequest {
    return AclInternalResourceRequestFromJSONTyped(json, false);
}

export function AclInternalResourceRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): AclInternalResourceRequest {
    if (json == null) {
        return json;
    }
    return {

        'resourceId': json['resourceId'],
        'resourceType': json['resourceType'],
        'tenantCode': json['tenantCode'],
    };
}

export function AclInternalResourceRequestToJSON(json: any): AclInternalResourceRequest {
    return AclInternalResourceRequestToJSONTyped(json, false);
}

export function AclInternalResourceRequestToJSONTyped(value?: AclInternalResourceRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'resourceId': value['resourceId'],
        'resourceType': value['resourceType'],
        'tenantCode': value['tenantCode'],
    };
}
