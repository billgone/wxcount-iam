/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface UpsertOAuth2ClientRequest {

    accessTokenTtlSeconds?: number;

    clientId: string;

    clientSecret: string;

    grantTypes?: Array<string>;

    scopes?: Array<string>;

    tenantCode: string;
}

export function instanceOfUpsertOAuth2ClientRequest(value: object): value is UpsertOAuth2ClientRequest {
    const v = value as Record<string, unknown>;
    if (!('clientId' in value) || v['clientId'] === undefined) return false;
    if (!('clientSecret' in value) || v['clientSecret'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    return true;
}

export function UpsertOAuth2ClientRequestFromJSON(json: any): UpsertOAuth2ClientRequest {
    return UpsertOAuth2ClientRequestFromJSONTyped(json, false);
}

export function UpsertOAuth2ClientRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): UpsertOAuth2ClientRequest {
    if (json == null) {
        return json;
    }
    return {

        'accessTokenTtlSeconds': json['accessTokenTtlSeconds'] == null ? undefined : json['accessTokenTtlSeconds'],
        'clientId': json['clientId'],
        'clientSecret': json['clientSecret'],
        'grantTypes': json['grantTypes'] == null ? undefined : json['grantTypes'],
        'scopes': json['scopes'] == null ? undefined : json['scopes'],
        'tenantCode': json['tenantCode'],
    };
}

export function UpsertOAuth2ClientRequestToJSON(json: any): UpsertOAuth2ClientRequest {
    return UpsertOAuth2ClientRequestToJSONTyped(json, false);
}

export function UpsertOAuth2ClientRequestToJSONTyped(value?: UpsertOAuth2ClientRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'accessTokenTtlSeconds': value['accessTokenTtlSeconds'],
        'clientId': value['clientId'],
        'clientSecret': value['clientSecret'],
        'grantTypes': value['grantTypes'],
        'scopes': value['scopes'],
        'tenantCode': value['tenantCode'],
    };
}
