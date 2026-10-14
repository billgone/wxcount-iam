/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';
import type { UserDirectoryResponse } from './UserDirectoryResponse';
import {
    UserDirectoryResponseFromJSON,
    UserDirectoryResponseFromJSONTyped,
    UserDirectoryResponseToJSON,
    UserDirectoryResponseToJSONTyped,
} from './UserDirectoryResponse';

export interface PageResultUserDirectoryResponse {

    content?: Array<UserDirectoryResponse>;

    hasNext?: boolean;

    hasPrevious?: boolean;

    page?: number;

    size?: number;

    totalElements?: number;

    totalPages?: number;
}

export function instanceOfPageResultUserDirectoryResponse(value: object): value is PageResultUserDirectoryResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function PageResultUserDirectoryResponseFromJSON(json: any): PageResultUserDirectoryResponse {
    return PageResultUserDirectoryResponseFromJSONTyped(json, false);
}

export function PageResultUserDirectoryResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): PageResultUserDirectoryResponse {
    if (json == null) {
        return json;
    }
    return {

        'content': json['content'] == null ? undefined : ((json['content'] as Array<any>).map(UserDirectoryResponseFromJSON)),
        'hasNext': json['hasNext'] == null ? undefined : json['hasNext'],
        'hasPrevious': json['hasPrevious'] == null ? undefined : json['hasPrevious'],
        'page': json['page'] == null ? undefined : json['page'],
        'size': json['size'] == null ? undefined : json['size'],
        'totalElements': json['totalElements'] == null ? undefined : json['totalElements'],
        'totalPages': json['totalPages'] == null ? undefined : json['totalPages'],
    };
}

export function PageResultUserDirectoryResponseToJSON(json: any): PageResultUserDirectoryResponse {
    return PageResultUserDirectoryResponseToJSONTyped(json, false);
}

export function PageResultUserDirectoryResponseToJSONTyped(value?: PageResultUserDirectoryResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'content': value['content'] == null ? undefined : ((value['content'] as Array<any>).map(UserDirectoryResponseToJSON)),
        'hasNext': value['hasNext'],
        'hasPrevious': value['hasPrevious'],
        'page': value['page'],
        'size': value['size'],
        'totalElements': value['totalElements'],
        'totalPages': value['totalPages'],
    };
}
