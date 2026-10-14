/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface TeamBrief {

    isPrimary?: boolean;

    positionCode?: string;

    teamCode?: string;

    teamId?: string;
}

export function instanceOfTeamBrief(value: object): value is TeamBrief {
    const v = value as Record<string, unknown>;
    return true;
}

export function TeamBriefFromJSON(json: any): TeamBrief {
    return TeamBriefFromJSONTyped(json, false);
}

export function TeamBriefFromJSONTyped(json: any, ignoreDiscriminator: boolean): TeamBrief {
    if (json == null) {
        return json;
    }
    return {

        'isPrimary': json['isPrimary'] == null ? undefined : json['isPrimary'],
        'positionCode': json['positionCode'] == null ? undefined : json['positionCode'],
        'teamCode': json['teamCode'] == null ? undefined : json['teamCode'],
        'teamId': json['teamId'] == null ? undefined : json['teamId'],
    };
}

export function TeamBriefToJSON(json: any): TeamBrief {
    return TeamBriefToJSONTyped(json, false);
}

export function TeamBriefToJSONTyped(value?: TeamBrief | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'isPrimary': value['isPrimary'],
        'positionCode': value['positionCode'],
        'teamCode': value['teamCode'],
        'teamId': value['teamId'],
    };
}
