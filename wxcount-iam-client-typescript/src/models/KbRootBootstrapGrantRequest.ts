/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface KbRootBootstrapGrantRequest {

    creatorUserId: string;

    kbRootCategoryId: string;

    tenantCode: string;
}

export function instanceOfKbRootBootstrapGrantRequest(value: object): value is KbRootBootstrapGrantRequest {
    const v = value as Record<string, unknown>;
    if (!('creatorUserId' in value) || v['creatorUserId'] === undefined) return false;
    if (!('kbRootCategoryId' in value) || v['kbRootCategoryId'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    return true;
}

export function KbRootBootstrapGrantRequestFromJSON(json: any): KbRootBootstrapGrantRequest {
    return KbRootBootstrapGrantRequestFromJSONTyped(json, false);
}

export function KbRootBootstrapGrantRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): KbRootBootstrapGrantRequest {
    if (json == null) {
        return json;
    }
    return {

        'creatorUserId': json['creatorUserId'],
        'kbRootCategoryId': json['kbRootCategoryId'],
        'tenantCode': json['tenantCode'],
    };
}

export function KbRootBootstrapGrantRequestToJSON(json: any): KbRootBootstrapGrantRequest {
    return KbRootBootstrapGrantRequestToJSONTyped(json, false);
}

export function KbRootBootstrapGrantRequestToJSONTyped(value?: KbRootBootstrapGrantRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'creatorUserId': value['creatorUserId'],
        'kbRootCategoryId': value['kbRootCategoryId'],
        'tenantCode': value['tenantCode'],
    };
}
