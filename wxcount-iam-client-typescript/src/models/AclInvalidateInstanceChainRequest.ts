/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface AclInvalidateInstanceChainRequest {

    newAncestorIds?: Set<string>;

    oldAncestorIds?: Set<string>;

    resourceType: string;

    tenantCode: string;
}

export function instanceOfAclInvalidateInstanceChainRequest(value: object): value is AclInvalidateInstanceChainRequest {
    const v = value as Record<string, unknown>;
    if (!('resourceType' in value) || v['resourceType'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    return true;
}

export function AclInvalidateInstanceChainRequestFromJSON(json: any): AclInvalidateInstanceChainRequest {
    return AclInvalidateInstanceChainRequestFromJSONTyped(json, false);
}

export function AclInvalidateInstanceChainRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): AclInvalidateInstanceChainRequest {
    if (json == null) {
        return json;
    }
    return {

        'newAncestorIds': json['newAncestorIds'] == null ? undefined : new Set(json['newAncestorIds']),
        'oldAncestorIds': json['oldAncestorIds'] == null ? undefined : new Set(json['oldAncestorIds']),
        'resourceType': json['resourceType'],
        'tenantCode': json['tenantCode'],
    };
}

export function AclInvalidateInstanceChainRequestToJSON(json: any): AclInvalidateInstanceChainRequest {
    return AclInvalidateInstanceChainRequestToJSONTyped(json, false);
}

export function AclInvalidateInstanceChainRequestToJSONTyped(value?: AclInvalidateInstanceChainRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'newAncestorIds': value['newAncestorIds'] == null ? undefined : Array.from(value['newAncestorIds'] as Set<any>),
        'oldAncestorIds': value['oldAncestorIds'] == null ? undefined : Array.from(value['oldAncestorIds'] as Set<any>),
        'resourceType': value['resourceType'],
        'tenantCode': value['tenantCode'],
    };
}
