/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface InviteAcceptRequest {

    password: string;

    tenantCode: string;

    token: string;

    username?: string;
}

export function instanceOfInviteAcceptRequest(value: object): value is InviteAcceptRequest {
    const v = value as Record<string, unknown>;
    if (!('password' in value) || v['password'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    if (!('token' in value) || v['token'] === undefined) return false;
    return true;
}

export function InviteAcceptRequestFromJSON(json: any): InviteAcceptRequest {
    return InviteAcceptRequestFromJSONTyped(json, false);
}

export function InviteAcceptRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): InviteAcceptRequest {
    if (json == null) {
        return json;
    }
    return {

        'password': json['password'],
        'tenantCode': json['tenantCode'],
        'token': json['token'],
        'username': json['username'] == null ? undefined : json['username'],
    };
}

export function InviteAcceptRequestToJSON(json: any): InviteAcceptRequest {
    return InviteAcceptRequestToJSONTyped(json, false);
}

export function InviteAcceptRequestToJSONTyped(value?: InviteAcceptRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'password': value['password'],
        'tenantCode': value['tenantCode'],
        'token': value['token'],
        'username': value['username'],
    };
}
