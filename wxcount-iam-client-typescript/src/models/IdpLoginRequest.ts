/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface IdpLoginRequest {

    identifier?: string;

    password?: string;

    tenantCode?: string;
}

export function instanceOfIdpLoginRequest(value: object): value is IdpLoginRequest {
    const v = value as Record<string, unknown>;
    return true;
}

export function IdpLoginRequestFromJSON(json: any): IdpLoginRequest {
    return IdpLoginRequestFromJSONTyped(json, false);
}

export function IdpLoginRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): IdpLoginRequest {
    if (json == null) {
        return json;
    }
    return {

        'identifier': json['identifier'] == null ? undefined : json['identifier'],
        'password': json['password'] == null ? undefined : json['password'],
        'tenantCode': json['tenantCode'] == null ? undefined : json['tenantCode'],
    };
}

export function IdpLoginRequestToJSON(json: any): IdpLoginRequest {
    return IdpLoginRequestToJSONTyped(json, false);
}

export function IdpLoginRequestToJSONTyped(value?: IdpLoginRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'identifier': value['identifier'],
        'password': value['password'],
        'tenantCode': value['tenantCode'],
    };
}
