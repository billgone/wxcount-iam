/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface AclInvalidateOwnerChainRequest {

    newEffectiveTeamId?: string;

    oldEffectiveTeamId?: string;

    resourceId: string;

    resourceType: string;

    tenantCode: string;
}

export function instanceOfAclInvalidateOwnerChainRequest(value: object): value is AclInvalidateOwnerChainRequest {
    const v = value as Record<string, unknown>;
    if (!('resourceId' in value) || v['resourceId'] === undefined) return false;
    if (!('resourceType' in value) || v['resourceType'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    return true;
}

export function AclInvalidateOwnerChainRequestFromJSON(json: any): AclInvalidateOwnerChainRequest {
    return AclInvalidateOwnerChainRequestFromJSONTyped(json, false);
}

export function AclInvalidateOwnerChainRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): AclInvalidateOwnerChainRequest {
    if (json == null) {
        return json;
    }
    return {

        'newEffectiveTeamId': json['newEffectiveTeamId'] == null ? undefined : json['newEffectiveTeamId'],
        'oldEffectiveTeamId': json['oldEffectiveTeamId'] == null ? undefined : json['oldEffectiveTeamId'],
        'resourceId': json['resourceId'],
        'resourceType': json['resourceType'],
        'tenantCode': json['tenantCode'],
    };
}

export function AclInvalidateOwnerChainRequestToJSON(json: any): AclInvalidateOwnerChainRequest {
    return AclInvalidateOwnerChainRequestToJSONTyped(json, false);
}

export function AclInvalidateOwnerChainRequestToJSONTyped(value?: AclInvalidateOwnerChainRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'newEffectiveTeamId': value['newEffectiveTeamId'],
        'oldEffectiveTeamId': value['oldEffectiveTeamId'],
        'resourceId': value['resourceId'],
        'resourceType': value['resourceType'],
        'tenantCode': value['tenantCode'],
    };
}
