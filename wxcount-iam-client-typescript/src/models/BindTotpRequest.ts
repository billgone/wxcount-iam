/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface BindTotpRequest {

    secret: string;

    totpCode: string;
}

export function instanceOfBindTotpRequest(value: object): value is BindTotpRequest {
    const v = value as Record<string, unknown>;
    if (!('secret' in value) || v['secret'] === undefined) return false;
    if (!('totpCode' in value) || v['totpCode'] === undefined) return false;
    return true;
}

export function BindTotpRequestFromJSON(json: any): BindTotpRequest {
    return BindTotpRequestFromJSONTyped(json, false);
}

export function BindTotpRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): BindTotpRequest {
    if (json == null) {
        return json;
    }
    return {

        'secret': json['secret'],
        'totpCode': json['totpCode'],
    };
}

export function BindTotpRequestToJSON(json: any): BindTotpRequest {
    return BindTotpRequestToJSONTyped(json, false);
}

export function BindTotpRequestToJSONTyped(value?: BindTotpRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'secret': value['secret'],
        'totpCode': value['totpCode'],
    };
}
