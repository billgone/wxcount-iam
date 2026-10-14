/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface ClientListResponse {

    clientId?: string;

    id?: string;

    name?: string;

    status?: ClientListResponseStatusEnum;
}

export const ClientListResponseStatusEnum = {
    Active: 'ACTIVE',
    Inactive: 'INACTIVE'
} as const;
export type ClientListResponseStatusEnum = typeof ClientListResponseStatusEnum[keyof typeof ClientListResponseStatusEnum];

export function instanceOfClientListResponse(value: object): value is ClientListResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function ClientListResponseFromJSON(json: any): ClientListResponse {
    return ClientListResponseFromJSONTyped(json, false);
}

export function ClientListResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): ClientListResponse {
    if (json == null) {
        return json;
    }
    return {

        'clientId': json['clientId'] == null ? undefined : json['clientId'],
        'id': json['id'] == null ? undefined : json['id'],
        'name': json['name'] == null ? undefined : json['name'],
        'status': json['status'] == null ? undefined : json['status'],
    };
}

export function ClientListResponseToJSON(json: any): ClientListResponse {
    return ClientListResponseToJSONTyped(json, false);
}

export function ClientListResponseToJSONTyped(value?: ClientListResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'clientId': value['clientId'],
        'id': value['id'],
        'name': value['name'],
        'status': value['status'],
    };
}
