/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';
import type { PositionResponse } from './PositionResponse';
import {
    PositionResponseFromJSON,
    PositionResponseFromJSONTyped,
    PositionResponseToJSON,
    PositionResponseToJSONTyped,
} from './PositionResponse';

export interface PageResultPositionResponse {

    content?: Array<PositionResponse>;

    hasNext?: boolean;

    hasPrevious?: boolean;

    page?: number;

    size?: number;

    totalElements?: number;

    totalPages?: number;
}

export function instanceOfPageResultPositionResponse(value: object): value is PageResultPositionResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function PageResultPositionResponseFromJSON(json: any): PageResultPositionResponse {
    return PageResultPositionResponseFromJSONTyped(json, false);
}

export function PageResultPositionResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): PageResultPositionResponse {
    if (json == null) {
        return json;
    }
    return {

        'content': json['content'] == null ? undefined : ((json['content'] as Array<any>).map(PositionResponseFromJSON)),
        'hasNext': json['hasNext'] == null ? undefined : json['hasNext'],
        'hasPrevious': json['hasPrevious'] == null ? undefined : json['hasPrevious'],
        'page': json['page'] == null ? undefined : json['page'],
        'size': json['size'] == null ? undefined : json['size'],
        'totalElements': json['totalElements'] == null ? undefined : json['totalElements'],
        'totalPages': json['totalPages'] == null ? undefined : json['totalPages'],
    };
}

export function PageResultPositionResponseToJSON(json: any): PageResultPositionResponse {
    return PageResultPositionResponseToJSONTyped(json, false);
}

export function PageResultPositionResponseToJSONTyped(value?: PageResultPositionResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'content': value['content'] == null ? undefined : ((value['content'] as Array<any>).map(PositionResponseToJSON)),
        'hasNext': value['hasNext'],
        'hasPrevious': value['hasPrevious'],
        'page': value['page'],
        'size': value['size'],
        'totalElements': value['totalElements'],
        'totalPages': value['totalPages'],
    };
}
