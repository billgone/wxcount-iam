/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface TenantView {

    code?: string;

    id?: string;

    name?: string;

    status?: string;
}

export function instanceOfTenantView(value: object): value is TenantView {
    const v = value as Record<string, unknown>;
    return true;
}

export function TenantViewFromJSON(json: any): TenantView {
    return TenantViewFromJSONTyped(json, false);
}

export function TenantViewFromJSONTyped(json: any, ignoreDiscriminator: boolean): TenantView {
    if (json == null) {
        return json;
    }
    return {

        'code': json['code'] == null ? undefined : json['code'],
        'id': json['id'] == null ? undefined : json['id'],
        'name': json['name'] == null ? undefined : json['name'],
        'status': json['status'] == null ? undefined : json['status'],
    };
}

export function TenantViewToJSON(json: any): TenantView {
    return TenantViewToJSONTyped(json, false);
}

export function TenantViewToJSONTyped(value?: TenantView | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'code': value['code'],
        'id': value['id'],
        'name': value['name'],
        'status': value['status'],
    };
}
