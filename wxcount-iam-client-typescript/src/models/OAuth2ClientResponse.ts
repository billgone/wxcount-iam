/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface OAuth2ClientResponse {

    accessTokenTtlSeconds?: number;

    clientId?: string;

    clientName?: string;

    grantTypes?: Array<string>;

    scopes?: Array<string>;

    status?: string;

    tenantCode?: string;
}

export function instanceOfOAuth2ClientResponse(value: object): value is OAuth2ClientResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function OAuth2ClientResponseFromJSON(json: any): OAuth2ClientResponse {
    return OAuth2ClientResponseFromJSONTyped(json, false);
}

export function OAuth2ClientResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): OAuth2ClientResponse {
    if (json == null) {
        return json;
    }
    return {

        'accessTokenTtlSeconds': json['accessTokenTtlSeconds'] == null ? undefined : json['accessTokenTtlSeconds'],
        'clientId': json['clientId'] == null ? undefined : json['clientId'],
        'clientName': json['clientName'] == null ? undefined : json['clientName'],
        'grantTypes': json['grantTypes'] == null ? undefined : json['grantTypes'],
        'scopes': json['scopes'] == null ? undefined : json['scopes'],
        'status': json['status'] == null ? undefined : json['status'],
        'tenantCode': json['tenantCode'] == null ? undefined : json['tenantCode'],
    };
}

export function OAuth2ClientResponseToJSON(json: any): OAuth2ClientResponse {
    return OAuth2ClientResponseToJSONTyped(json, false);
}

export function OAuth2ClientResponseToJSONTyped(value?: OAuth2ClientResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'accessTokenTtlSeconds': value['accessTokenTtlSeconds'],
        'clientId': value['clientId'],
        'clientName': value['clientName'],
        'grantTypes': value['grantTypes'],
        'scopes': value['scopes'],
        'status': value['status'],
        'tenantCode': value['tenantCode'],
    };
}
