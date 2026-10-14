/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface RegisterRequest {

    email: string;

    password: string;

    tenantCode: string;

    username?: string;
}

export function instanceOfRegisterRequest(value: object): value is RegisterRequest {
    const v = value as Record<string, unknown>;
    if (!('email' in value) || v['email'] === undefined) return false;
    if (!('password' in value) || v['password'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    return true;
}

export function RegisterRequestFromJSON(json: any): RegisterRequest {
    return RegisterRequestFromJSONTyped(json, false);
}

export function RegisterRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): RegisterRequest {
    if (json == null) {
        return json;
    }
    return {

        'email': json['email'],
        'password': json['password'],
        'tenantCode': json['tenantCode'],
        'username': json['username'] == null ? undefined : json['username'],
    };
}

export function RegisterRequestToJSON(json: any): RegisterRequest {
    return RegisterRequestToJSONTyped(json, false);
}

export function RegisterRequestToJSONTyped(value?: RegisterRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'email': value['email'],
        'password': value['password'],
        'tenantCode': value['tenantCode'],
        'username': value['username'],
    };
}
